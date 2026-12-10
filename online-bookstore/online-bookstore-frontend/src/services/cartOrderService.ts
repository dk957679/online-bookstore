
import api from './api'

export type CartItem = {
  cartItemId: number
  bookId: number
  title: string
  author: string
  price: number
  quantity: number
  subtotal: number
}

export type Cart = {
  cartId: number
  userId: number
  items: CartItem[]
  totalItems: number
  totalPrice: number
}

export type OrderItem = {
  orderItemId: number
  bookId: number
  bookTitle: string
  bookAuthor: string
  unitPrice: number
  quantity: number
  subtotal: number
}

export type Order = {
  orderId: number
  userId: number
  customerName: string
  items: OrderItem[]
  totalItems: number
  totalAmount: number
  status: string
  createdAt: string
}

export type Payment = {
  paymentId: number
  orderId: number
  amount: number
  status: string
  paymentMethod: string
  transactionReference: string
  createdAt: string
}

export async function getCart(): Promise<Cart> {
  const response = await api.get('/cart')
  return response.data
}

export async function addCartItem(bookId: number, quantity: number) {
  const response = await api.post('/cart/items', { bookId, quantity })
  return response.data as Cart
}

export async function updateCartItem(cartItemId: number, quantity: number) {
  const response = await api.put(`/cart/items/${cartItemId}`, { quantity })
  return response.data as Cart
}

export async function removeCartItem(cartItemId: number) {
  const response = await api.delete(`/cart/items/${cartItemId}`)
  return response.data as Cart
}

export async function clearCart() {
  const response = await api.delete('/cart')
  return response.data as Cart
}

export async function placeOrder() {
  const response = await api.post('/orders/checkout')
  return response.data as { message: string; order: Order }
}

export async function simulatePayment(orderId: number, successful: boolean) {
  const response = await api.post(
    `/payments/orders/${orderId}/simulate`,
    { successful },
  )
  return response.data as Payment
}

export async function getMyOrders(): Promise<Order[]> {
  const response = await api.get('/orders/my-orders')
  return Array.isArray(response.data) ? response.data : response.data.content ?? []
}

export async function getOrder(orderId: number): Promise<Order> {
  const response = await api.get(`/orders/${orderId}`)
  return response.data
}
