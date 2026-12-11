
import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { ArrowLeft, Package, ShoppingBag } from 'lucide-react'
import { getMyOrders, getOrder, type Order } from '../services/cartOrderService'

export default function OrdersPage() {
  const { orderId } = useParams<{ orderId: string }>()

  const [orders, setOrders] = useState<Order[]>([])
  const [selectedOrder, setSelectedOrder] = useState<Order | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    async function loadOrders() {
      try {
        setLoading(true)
        setError('')

        if (orderId) {
          const data = await getOrder(Number(orderId))
          setSelectedOrder(data)
        } else {
          const data = await getMyOrders()
          setOrders(data)
          setSelectedOrder(null)
        }
      } catch (err: any) {
        setError(
            err.response?.data?.message ||
            'Unable to load order information.',
        )
      } finally {
        setLoading(false)
      }
    }

    loadOrders()
  }, [orderId])

  const money = (amount: number) =>
      `₹${Number(amount || 0).toFixed(2)}`

  const statusStyle = (status: string) => {
    if (status === 'CONFIRMED') return 'bg-green-100 text-green-700'
    if (status === 'CANCELLED') return 'bg-red-100 text-red-700'
    return 'bg-amber-100 text-amber-700'
  }

  if (loading) {
    return (
        <div className="flex min-h-screen items-center justify-center bg-[#faf9f6]">
          Loading orders...
        </div>
    )
  }

  return (
      <div className="min-h-screen bg-[#faf9f6] text-[#172033]">
        <header className="border-b border-[#eeece6] bg-white px-5 py-5">
          <div className="mx-auto flex max-w-6xl items-center justify-between gap-4">
            <Link to="/customer/dashboard" className="text-2xl font-black">
              Book<span className="text-[#e87942]">Nest</span>
            </Link>

            <Link
                to="/customer/dashboard"
                className="flex items-center gap-2 text-sm font-bold text-[#687080] transition hover:text-[#e87942]"
            >
              <ArrowLeft size={17} />
              Customer Dashboard
            </Link>
          </div>
        </header>

        <main className="mx-auto max-w-6xl px-5 py-10">
          {error && (
              <div className="mb-6 rounded-xl bg-red-50 p-5 text-sm text-red-700">
                {error}
              </div>
          )}

          {orderId && selectedOrder ? (
              <>
                <Link
                    to="/orders"
                    className="mb-6 inline-flex items-center gap-2 text-sm font-bold text-[#e87942]"
                >
                  <ArrowLeft size={16} />
                  Back to My Orders
                </Link>

                <section className="rounded-2xl bg-white p-6 shadow-sm md:p-8">
                  <div className="flex flex-wrap items-center justify-between gap-4">
                    <div>
                      <p className="text-xs font-bold uppercase tracking-widest text-[#e87942]">
                        Order Details
                      </p>

                      <h1 className="mt-2 text-2xl font-black">
                        Order #{selectedOrder.orderId}
                      </h1>
                    </div>

                    <span
                        className={`rounded-full px-4 py-2 text-xs font-bold ${statusStyle(selectedOrder.status)}`}
                    >
                  {selectedOrder.status}
                </span>
                  </div>

                  <div className="mt-6 grid gap-3 rounded-xl bg-[#faf9f6] p-5 text-sm sm:grid-cols-2">
                    <p>
                      <strong>Customer:</strong> {selectedOrder.customerName}
                    </p>

                    <p>
                      <strong>Order date:</strong>{' '}
                      {new Date(selectedOrder.createdAt).toLocaleString()}
                    </p>

                    <p>
                      <strong>Total items:</strong> {selectedOrder.totalItems}
                    </p>

                    <p>
                      <strong>Total amount:</strong>{' '}
                      {money(selectedOrder.totalAmount)}
                    </p>
                  </div>

                  <h2 className="mt-8 text-lg font-black">
                    Books in this order
                  </h2>

                  <div className="mt-4 divide-y divide-[#eeece6]">
                    {selectedOrder.items.map((item) => (
                        <div
                            key={item.orderItemId}
                            className="flex flex-wrap justify-between gap-4 py-5"
                        >
                          <div>
                            <p className="font-bold">{item.bookTitle}</p>

                            <p className="mt-1 text-xs text-[#858b96]">
                              {item.bookAuthor}
                            </p>

                            <p className="mt-2 text-xs text-[#687080]">
                              {money(item.unitPrice)} × {item.quantity}
                            </p>
                          </div>

                          <p className="font-black">
                            {money(item.subtotal)}
                          </p>
                        </div>
                    ))}
                  </div>
                </section>
              </>
          ) : !orderId ? (
              <>
                <div className="mb-8 flex items-center gap-3">
                  <Package size={30} />

                  <div>
                    <h1 className="text-3xl font-black">My Orders</h1>

                    <p className="mt-1 text-sm text-[#858b96]">
                      Track your BookNest purchases.
                    </p>
                  </div>
                </div>

                {orders.length === 0 ? (
                    <div className="rounded-2xl bg-white px-6 py-16 text-center">
                      <ShoppingBag
                          className="mx-auto text-[#b0a99e]"
                          size={45}
                      />

                      <h2 className="mt-4 text-xl font-black">
                        No orders yet
                      </h2>

                      <p className="mt-2 text-sm text-[#858b96]">
                        Your completed checkouts will appear here.
                      </p>

                      <Link
                          to="/"
                          className="mt-6 inline-block rounded-xl bg-[#172033] px-6 py-3 text-sm font-bold text-white"
                      >
                        Browse Books
                      </Link>
                    </div>
                ) : (
                    <div className="grid gap-4">
                      {orders.map((order) => (
                          <article
                              key={order.orderId}
                              className="rounded-2xl bg-white p-6 shadow-sm"
                          >
                            <div className="flex flex-wrap items-center justify-between gap-4">
                              <div>
                                <p className="text-xs text-[#858b96]">
                                  Order number
                                </p>

                                <h2 className="mt-1 text-lg font-black">
                                  #{order.orderId}
                                </h2>

                                <p className="mt-2 text-xs text-[#858b96]">
                                  {new Date(order.createdAt).toLocaleString()}
                                </p>
                              </div>

                              <div className="text-right">
                        <span
                            className={`rounded-full px-3 py-2 text-xs font-bold ${statusStyle(order.status)}`}
                        >
                          {order.status}
                        </span>

                                <p className="mt-3 text-lg font-black">
                                  {money(order.totalAmount)}
                                </p>

                                <p className="text-xs text-[#858b96]">
                                  {order.totalItems} items
                                </p>
                              </div>
                            </div>

                            <Link
                                to={`/orders/${order.orderId}`}
                                className="mt-5 inline-block rounded-xl border border-[#e8e5de] px-5 py-2.5 text-sm font-bold transition hover:border-[#e87942] hover:text-[#e87942]"
                            >
                              View Order Details
                            </Link>
                          </article>
                      ))}
                    </div>
                )}
              </>
          ) : null}
        </main>
      </div>
  )
}
