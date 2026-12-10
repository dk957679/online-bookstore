
package com.bookstore.service;

import com.bookstore.dto.payment.PaymentResponseDTO;
import com.bookstore.dto.payment.SimulatePaymentRequestDTO;
import com.bookstore.entity.AppUser;
import com.bookstore.entity.Book;
import com.bookstore.entity.InventoryMovement;
import com.bookstore.entity.Order;
import com.bookstore.entity.OrderItem;
import com.bookstore.entity.Payment;
import com.bookstore.enums.InventoryMovementType;
import com.bookstore.enums.NotificationType;
import com.bookstore.enums.OrderStatus;
import com.bookstore.enums.PaymentStatus;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.InventoryMovementRepository;
import com.bookstore.repository.OrderRepository;
import com.bookstore.repository.PaymentRepository;
import com.bookstore.repository.UserRepository;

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
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final InventoryMovementRepository movementRepository;
    private final InventoryAlertService inventoryAlertService;
    private final NotificationService notificationService;

    private static final Logger log =
            LoggerFactory.getLogger(PaymentService.class);

    public PaymentService(
            PaymentRepository paymentRepository,
            OrderRepository orderRepository,
            UserRepository userRepository,
            BookRepository bookRepository,
            InventoryMovementRepository movementRepository,
            InventoryAlertService inventoryAlertService,NotificationService notificationService) {

        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
        this.movementRepository = movementRepository;
        this.inventoryAlertService = inventoryAlertService;
        this.notificationService = notificationService;
    }

    // =====================================================
    // 1. SIMULATE PAYMENT
    // =====================================================

    @Transactional
    public PaymentResponseDTO simulatePayment(
            Long orderId,
            SimulatePaymentRequestDTO request) {

        // 1. Get authenticated customer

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

        // 2. Lock and fetch only this customer's order

        Order order = orderRepository
                .findByIdAndUserIdForUpdate(orderId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                ));

        // 3. Only pending orders can be paid

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Payment can only be processed for pending orders"
            );
        }

        // 4. Validate order items

        if (order.getOrderItems() == null
                || order.getOrderItems().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot process payment for an empty order"
            );
        }

        // 5. Recalculate order total from order item snapshots

        BigDecimal calculatedTotal = order.getOrderItems()
                .stream()
                .map(item -> item.getUnitPrice().multiply(
                        BigDecimal.valueOf(item.getQuantity())
                ))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 6. Validate stored order amount

        if (order.getTotalAmount() == null
                || order.getTotalAmount().compareTo(calculatedTotal) != 0
                || calculatedTotal.compareTo(BigDecimal.ZERO) <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Order amount validation failed"
            );
        }

        // 7. Prevent duplicate payment records

        if (paymentRepository.existsByOrderId(orderId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Payment has already been processed for this order"
            );
        }

        // 8. Create payment record

        Payment payment = new Payment();

        payment.setOrder(order);
        payment.setAmount(order.getTotalAmount());
        payment.setPaymentMethod("SIMULATED");

        payment.setTransactionReference(
                "SIM-" + UUID.randomUUID()
        );

        // 9. Simulate payment result

        if (Boolean.TRUE.equals(request.successful())) {

            // Successful payment

            payment.setStatus(PaymentStatus.SUCCESS);
            order.setStatus(OrderStatus.CONFIRMED);

        } else {

            // Failed payment

            payment.setStatus(PaymentStatus.FAILED);
            order.setStatus(OrderStatus.CANCELLED);

            // Restore stock after failed payment.
            // Sort by book ID to maintain consistent lock ordering.

            List<OrderItem> sortedOrderItems = order.getOrderItems()
                    .stream()
                    .sorted(Comparator.comparing(
                            item -> item.getBook().getId()
                    ))
                    .toList();

            for (OrderItem orderItem : sortedOrderItems) {

                Long bookId = orderItem.getBook().getId();

                // Lock the book before restoring stock

                Book book = bookRepository.findByIdForUpdate(bookId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Book not found with ID: " + bookId
                        ));

                // Capture previous and updated stock

                int previousStock = book.getStockQuantity();

                int newStock = previousStock + orderItem.getQuantity();

                book.setStockQuantity(newStock);

                // Save updated book stock

                bookRepository.save(book);

                // Create inventory movement history

                InventoryMovement movement = new InventoryMovement();

                movement.setBook(book);

                movement.setMovementType(
                        InventoryMovementType.ORDER_RESTORATION
                );

                movement.setQuantity(orderItem.getQuantity());

                movement.setPreviousStock(previousStock);

                movement.setNewStock(newStock);

                movement.setReason(
                        "Stock restored after failed payment"
                );

                movement.setReferenceOrderId(order.getId());

                movement.setPerformedBy(user);

                movementRepository.save(movement);

                // Synchronize low-stock alert

                inventoryAlertService.synchronizeStockAlert(book);
            }
        }
// 10. Create payment notification

        if (Boolean.TRUE.equals(request.successful())) {

            notificationService.createForUser(
                    user,
                    NotificationType.PAYMENT_SUCCESS,
                    "Payment successful",
                    "Payment for order #" + order.getId()
                            + " was successful.",
                    "ORDER",
                    order.getId()
            );

        } else {

            notificationService.createForUser(
                    user,
                    NotificationType.PAYMENT_FAILED,
                    "Payment failed",
                    "Payment for order #" + order.getId()
                            + " failed. The order was cancelled.",
                    "ORDER",
                    order.getId()
            );
        }

        // 10. Save payment and order

        Payment savedPayment = paymentRepository.save(payment);

        orderRepository.save(order);
        log.info(
                "Payment processed. orderId={}, paymentId={}, status={}",
                order.getId(),
                savedPayment.getId(),
                savedPayment.getStatus()
        );

        // 11. Return payment details

        return convertToDTO(savedPayment);
    }

    // =====================================================
    // 2. CONVERT PAYMENT ENTITY TO RESPONSE DTO
    // =====================================================

    private PaymentResponseDTO convertToDTO(Payment payment) {

        return new PaymentResponseDTO(
                payment.getId(),
                payment.getOrder().getId(),
                payment.getAmount(),
                payment.getStatus(),
                payment.getPaymentMethod(),
                payment.getTransactionReference(),
                payment.getCreatedAt()
        );
    }

    // =====================================================
    // 3. CUSTOMER PAYMENT HISTORY
    // =====================================================

    @Transactional(readOnly = true)
    public List<PaymentResponseDTO> getMyPayments() {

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

        List<Payment> payments = paymentRepository
                .findAllByOrderUserIdOrderByCreatedAtDesc(user.getId());

        return payments.stream()
                .map(this::convertToDTO)
                .toList();
    }

    // =====================================================
    // 4. CUSTOMER GET PAYMENT BY ID
    // =====================================================

    @Transactional(readOnly = true)
    public PaymentResponseDTO getPaymentById(Long paymentId) {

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

        Payment payment = paymentRepository
                .findByIdAndOrderUserId(paymentId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payment not found"
                ));

        return convertToDTO(payment);
    }

    // =====================================================
    // 5. ADMIN GET ALL PAYMENTS WITH PAGINATION
    // =====================================================

    @Transactional(readOnly = true)
    public Page<PaymentResponseDTO> getAllPayments(
            PaymentStatus status,
            int page,
            int size,
            String sortBy,
            String direction) {

        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page number cannot be negative"
            );
        }

        if (size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size must be between 1 and 100"
            );
        }

        List<String> allowedFields = List.of(
                "id",
                "createdAt",
                "amount",
                "status"
        );

        if (!allowedFields.contains(sortBy)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sorting field"
            );
        }

        Sort.Direction sortDirection;

        try {
            sortDirection = Sort.Direction.fromString(direction);

        } catch (IllegalArgumentException exception) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Direction must be asc or desc"
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );

        Page<Payment> paymentPage;

        if (status == null) {

            paymentPage = paymentRepository.findAll(pageable);

        } else {

            paymentPage = paymentRepository.findAllByStatus(
                    status,
                    pageable
            );
        }

        return paymentPage.map(this::convertToDTO);
    }

    // =====================================================
    // 6. ADMIN GET PAYMENT DETAILS
    // =====================================================

    @Transactional(readOnly = true)
    public PaymentResponseDTO getPaymentDetails(Long paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payment not found"
                ));

        return convertToDTO(payment);
    }
}
