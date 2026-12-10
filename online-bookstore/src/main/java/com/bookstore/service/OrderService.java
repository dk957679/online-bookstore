package com.bookstore.service;

import com.bookstore.dto.order.CheckoutResponseDTO;
import com.bookstore.dto.order.OrderItemResponseDTO;
import com.bookstore.dto.order.OrderResponseDTO;
import com.bookstore.dto.order.UpdateOrderStatusRequestDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bookstore.entity.AppUser;
import com.bookstore.entity.Book;
import com.bookstore.entity.Cart;
import com.bookstore.entity.CartItem;
import com.bookstore.entity.InventoryMovement;
import com.bookstore.entity.Order;
import com.bookstore.entity.OrderItem;

import com.bookstore.enums.InventoryMovementType;
import com.bookstore.enums.NotificationType;
import com.bookstore.enums.OrderStatus;

import com.bookstore.repository.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.http.HttpStatus;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {
    private static final Logger log =
            LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final InventoryMovementRepository movementRepository;
    private final InventoryAlertService inventoryAlertService;
    private final NotificationService notificationService;

    public OrderService(
            OrderRepository orderRepository,
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            BookRepository bookRepository,
            UserRepository userRepository,
            InventoryMovementRepository movementRepository,
            InventoryAlertService inventoryAlertService,
            NotificationService notificationService) {

        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.movementRepository = movementRepository;
        this.inventoryAlertService = inventoryAlertService;
        this.notificationService = notificationService;
    }

    // =========================================================
    // 1. CUSTOMER CHECKOUT
    // =========================================================

    @Transactional
    public CheckoutResponseDTO checkout() {

        // 1. Get the authenticated customer
        Object principal = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        String email = ((UserDetails) principal).getUsername();

        AppUser user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        // 2. Lock the customer's cart
        Cart cart = cartRepository.findByUserIdForUpdate(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Shopping cart not found"
                ));

        // 3. Get cart items
        List<CartItem> cartItems = new ArrayList<>(
                cartItemRepository.findAllByCartId(cart.getId())
        );

        if (cartItems.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Shopping cart is empty"
            );
        }

        // 4. Sort by book ID before locking to reduce deadlock risk
        cartItems.sort(
                Comparator.comparing(item -> item.getBook().getId())
        );

        Map<Long, Book> lockedBooks = new HashMap<>();

        // 5. Lock each book and validate its current stock
        for (CartItem cartItem : cartItems) {

            Long bookId = cartItem.getBook().getId();

            Book book = bookRepository.findByIdForUpdate(bookId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Book not found with ID: " + bookId
                    ));

            if (cartItem.getQuantity() == null
                    || cartItem.getQuantity() <= 0) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid quantity in shopping cart"
                );
            }

            if (book.getStockQuantity() == null
                    || book.getStockQuantity() < cartItem.getQuantity()) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Insufficient stock for book: " + book.getTitle()
                );
            }

            lockedBooks.put(bookId, book);
        }

        // 6. Create a new order
        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);

        BigDecimal totalAmount = BigDecimal.ZERO;

        List<InventoryMovement> inventoryMovements = new ArrayList<>();

        // 7. Create order items and reduce inventory
        for (CartItem cartItem : cartItems) {

            Book book = lockedBooks.get(cartItem.getBook().getId());

            BigDecimal unitPrice = book.getPrice();

            BigDecimal subtotal = unitPrice.multiply(
                    BigDecimal.valueOf(cartItem.getQuantity())
            );

            OrderItem orderItem = new OrderItem();

            orderItem.setOrder(order);
            orderItem.setBook(book);
            orderItem.setBookTitle(book.getTitle());
            orderItem.setBookAuthor(book.getAuthor());
            orderItem.setUnitPrice(unitPrice);
            orderItem.setQuantity(cartItem.getQuantity());

            order.getOrderItems().add(orderItem);

            totalAmount = totalAmount.add(subtotal);

            // Reduce available stock
            int previousStock = book.getStockQuantity();

            int newStock = previousStock - cartItem.getQuantity();

            book.setStockQuantity(newStock);
            inventoryAlertService.synchronizeStockAlert(book);

            // Create inventory movement history
            InventoryMovement movement = new InventoryMovement();

            movement.setBook(book);
            movement.setMovementType(
                    InventoryMovementType.ORDER_DEDUCTION
            );
            movement.setQuantity(cartItem.getQuantity());
            movement.setPreviousStock(previousStock);
            movement.setNewStock(newStock);
            movement.setReason("Stock deducted during checkout");
            movement.setPerformedBy(user);

            inventoryMovements.add(movement);
        }

        // 8. Set total amount
        order.setTotalAmount(totalAmount);

        // 9. Save order and its items
        Order savedOrder = orderRepository.save(order);
        notificationService.createForUser(
                user,
                NotificationType.ORDER_PLACED,
                "Order placed successfully",
                "Your order #" + order.getId() + " has been placed successfully.",
                "ORDER",
                order.getId()
        );

        // 10. Connect inventory movements with the saved order
        for (InventoryMovement movement : inventoryMovements) {
            movement.setReferenceOrderId(savedOrder.getId());
        }

        movementRepository.saveAll(inventoryMovements);

        // 11. Clear cart items after successful order creation
        cartItemRepository.deleteAll(cartItems);
        log.info(
                "Order placed successfully. orderId={}, userId={}, totalAmount={}",
                savedOrder.getId(),
                user.getId(),
                savedOrder.getTotalAmount()
        );
        // 12. Return response
        return new CheckoutResponseDTO(
                "Order placed successfully",
                convertToDTO(savedOrder)
        );
    }

    // =========================================================
    // 2. CONVERT ORDER ENTITY INTO RESPONSE DTO
    // =========================================================

    private OrderResponseDTO convertToDTO(Order order) {

        List<OrderItemResponseDTO> items =
                order.getOrderItems()
                        .stream()
                        .map(item -> {

                            BigDecimal subtotal =
                                    item.getUnitPrice().multiply(
                                            BigDecimal.valueOf(
                                                    item.getQuantity()
                                            )
                                    );

                            return new OrderItemResponseDTO(
                                    item.getId(),
                                    item.getBook().getId(),
                                    item.getBookTitle(),
                                    item.getBookAuthor(),
                                    item.getUnitPrice(),
                                    item.getQuantity(),
                                    subtotal
                            );
                        })
                        .toList();

        int totalItems = items.stream()
                .mapToInt(OrderItemResponseDTO::quantity)
                .sum();

        return new OrderResponseDTO(
                order.getId(),
                order.getUser().getId(),
                order.getUser().getName(),
                items,
                totalItems,
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt()
        );
    }

    // =========================================================
    // 3. CUSTOMER - GET MY ORDERS
    // =========================================================

    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getMyOrders() {

        Object principal = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        String email = ((UserDetails) principal).getUsername();

        AppUser user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        List<Order> orders =
                orderRepository.findAllByUserIdOrderByCreatedAtDesc(
                        user.getId()
                );

        return orders.stream()
                .map(this::convertToDTO)
                .toList();
    }

    // =========================================================
    // 4. CUSTOMER - GET ORDER BY ID
    // =========================================================

    @Transactional(readOnly = true)
    public OrderResponseDTO getOrderById(Long orderId) {

        Object principal = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        String email = ((UserDetails) principal).getUsername();

        AppUser user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        Order order = orderRepository
                .findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                ));

        return convertToDTO(order);
    }

    // =========================================================
    // 5. ADMIN - GET ALL ORDERS
    // =========================================================

    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getAllOrders() {

        List<Order> orders =
                orderRepository.findAllByOrderByCreatedAtDesc();

        return orders.stream()
                .map(this::convertToDTO)
                .toList();
    }

    // =========================================================
    // 6. ADMIN - UPDATE ORDER STATUS / CANCEL ORDER
    // =========================================================

    @Transactional
    public OrderResponseDTO updateOrderStatus(
            Long orderId,
            UpdateOrderStatusRequestDTO dto) {

        // Lock the order before updating its status
        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                ));

        // Admin can only cancel pending orders.
        // Confirmation must happen through successful payment.
        if (dto.status() != OrderStatus.CANCELLED) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Admin can only cancel orders. "
                            + "Order confirmation happens after successful payment."
            );
        }

        // Only pending orders can be cancelled
        if (order.getStatus() != OrderStatus.PENDING) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only pending orders can be cancelled"
            );
        }

        // Lock books before restoring their stock
        List<OrderItem> orderItems = new ArrayList<>(
                order.getOrderItems()
        );

        orderItems.sort(
                Comparator.comparing(item -> item.getBook().getId())
        );

        List<InventoryMovement> inventoryMovements = new ArrayList<>();

        // Restore stock and record inventory movement
        for (OrderItem orderItem : orderItems) {

            Long bookId = orderItem.getBook().getId();

            Book book = bookRepository.findByIdForUpdate(bookId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Book not found with ID: " + bookId
                    ));

            int previousStock = book.getStockQuantity();

            int newStock = previousStock + orderItem.getQuantity();

            book.setStockQuantity(newStock);
            inventoryAlertService.synchronizeStockAlert(book);

            // Create inventory restoration history
            InventoryMovement movement = new InventoryMovement();

            movement.setBook(book);
            movement.setMovementType(
                    InventoryMovementType.ORDER_RESTORATION
            );
            movement.setQuantity(orderItem.getQuantity());
            movement.setPreviousStock(previousStock);
            movement.setNewStock(newStock);
            movement.setReason(
                    "Stock restored after admin cancellation"
            );
            movement.setReferenceOrderId(order.getId());

            inventoryMovements.add(movement);
        }

        // Save inventory movement records
        movementRepository.saveAll(inventoryMovements);

        // Update order status
        order.setStatus(OrderStatus.CANCELLED);

        Order updatedOrder = orderRepository.save(order);

        log.info(
                "Order cancelled successfully. orderId={}, status={}, restoredItemCount={}",
                updatedOrder.getId(),
                updatedOrder.getStatus(),
                orderItems.size()
        );

        return convertToDTO(updatedOrder);
    }

    // =========================================================
    // 7. ADMIN - GET ALL ORDERS WITH PAGINATION
    // =========================================================

    @Transactional(readOnly = true)
    public Page<OrderResponseDTO> getAllOrdersWithPagination(
            int page,
            int size,
            String sortBy,
            String direction) {

        // Validate page number
        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page number cannot be negative"
            );
        }

        // Validate page size
        if (size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size must be between 1 and 100"
            );
        }

        // Allow only supported sorting fields
        List<String> allowedFields = List.of(
                "id",
                "createdAt",
                "totalAmount",
                "status"
        );

        if (!allowedFields.contains(sortBy)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sorting field"
            );
        }

        // Validate sorting direction
        Sort.Direction sortDirection;

        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Direction must be asc or desc"
            );
        }

        // Create Pageable object
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );

        // Fetch paginated orders
        Page<Order> orderPage = orderRepository.findAll(pageable);

        return orderPage.map(this::convertToDTO);
    }

    // =========================================================
    // 8. CUSTOMER - GET MY ORDERS WITH PAGINATION
    // =========================================================

    @Transactional(readOnly = true)
    public Page<OrderResponseDTO> getMyOrdersWithPagination(
            int page,
            int size,
            String sortBy,
            String direction) {

        // Validate page number
        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page number cannot be negative"
            );
        }

        // Validate page size
        if (size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size must be between 1 and 100"
            );
        }

        // Validate sorting fields
        List<String> allowedFields = List.of(
                "id",
                "createdAt",
                "totalAmount",
                "status"
        );

        if (!allowedFields.contains(sortBy)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sorting field"
            );
        }

        // Validate sorting direction
        Sort.Direction sortDirection;

        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Direction must be asc or desc"
            );
        }

        // Get authenticated customer
        Object principal = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        String email = ((UserDetails) principal).getUsername();

        // Find customer
        AppUser user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        // Create pagination request
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );

        // Fetch only this customer's orders
        Page<Order> orderPage = orderRepository
                .findAllByUserId(user.getId(), pageable);

        return orderPage.map(this::convertToDTO);
    }
}