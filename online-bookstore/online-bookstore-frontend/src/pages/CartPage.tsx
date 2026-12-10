
import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import {
  ArrowLeft, ShoppingBag, Trash2, Plus, Minus,
  CreditCard, CheckCircle, XCircle
} from 'lucide-react'
import {
  getCart,
  updateCartItem,
  removeCartItem,
  clearCart,
  placeOrder,
  simulatePayment,
  type Cart,
  type Order,
  type Payment,
} from '../services/cartOrderService'

const emptyCart: Cart = {
  cartId: 0,
  userId: 0,
  items: [],
  totalItems: 0,
  totalPrice: 0,
}

export default function CartPage() {
  const navigate = useNavigate()

  const [cart, setCart] = useState<Cart>(emptyCart)
  const [loading, setLoading] = useState(true)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [pendingOrder, setPendingOrder] = useState<Order | null>(null)
  const [payment, setPayment] = useState<Payment | null>(null)

  async function loadCart() {
    try {
      setLoading(true)
      setError('')
      const data = await getCart()
      setCart(data)
    } catch (err: any) {
      if (err.response?.status === 404) {
        setCart(emptyCart)
      } else {
        setError('Unable to load your cart. Please try again.')
      }
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    loadCart()
  }, [])

  async function changeQuantity(cartItemId: number, quantity: number) {
    if (quantity < 1) return

    try {
      setBusy(true)
      const updated = await updateCartItem(cartItemId, quantity)
      setCart(updated)
      setError('')
    } catch (err: any) {
      setError(err.response?.data?.message || 'Unable to update quantity.')
    } finally {
      setBusy(false)
    }
  }

  async function deleteItem(cartItemId: number) {
    try {
      setBusy(true)
      const updated = await removeCartItem(cartItemId)
      setCart(updated)
      setError('')
    } catch (err: any) {
      setError(err.response?.data?.message || 'Unable to remove this book.')
    } finally {
      setBusy(false)
    }
  }

  async function handleClearCart() {
    if (!window.confirm('Are you sure you want to clear your cart?')) return

    try {
      setBusy(true)
      const updated = await clearCart()
      setCart(updated)
      setError('')
    } catch {
      setError('Unable to clear your cart.')
    } finally {
      setBusy(false)
    }
  }

  async function handleCheckout() {
    try {
      setBusy(true)
      setError('')
      const response = await placeOrder()
      setPendingOrder(response.order)
      setPayment(null)
      setCart(emptyCart)
    } catch (err: any) {
      setError(err.response?.data?.message || 'Checkout failed. Please check your cart and stock.')
    } finally {
      setBusy(false)
    }
  }

  async function handlePayment(successful: boolean) {
    if (!pendingOrder) return

    try {
      setBusy(true)
      setError('')
      const result = await simulatePayment(pendingOrder.orderId, successful)
      setPayment(result)

      setPendingOrder((current) =>
        current
          ? { ...current, status: successful ? 'CONFIRMED' : 'CANCELLED' }
          : null,
      )
    } catch (err: any) {
      setError(err.response?.data?.message || 'Unable to process simulated payment.')
    } finally {
      setBusy(false)
    }
  }

  const money = (amount: number) =>
    `₹${Number(amount || 0).toFixed(2)}`

  if (loading) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-[#faf9f6]">
        Loading your shopping cart...
      </div>
    )
  }

  return (
    <div className="min-h-screen bg-[#faf9f6] text-[#172033]">
      <header className="border-b border-[#eeece6] bg-white px-5 py-5">
        <div className="mx-auto flex max-w-6xl items-center justify-between">
          <Link to="/" className="text-2xl font-black">
            Book<span className="text-[#e87942]">Nest</span>
          </Link>
          <Link to="/" className="flex items-center gap-2 text-sm font-bold text-[#687080]">
            <ArrowLeft size={17} /> Continue shopping
          </Link>
        </div>
      </header>

      <main className="mx-auto max-w-6xl px-5 py-10">
        <div className="mb-8 flex items-center gap-3">
          <ShoppingBag size={28} />
          <div>
            <h1 className="text-3xl font-black">Shopping Cart</h1>
            <p className="mt-1 text-sm text-[#858b96]">
              Review your books before checkout.
            </p>
          </div>
        </div>

        {error && (
          <div className="mb-6 rounded-xl bg-red-50 p-4 text-sm text-red-700">
            {error}
          </div>
        )}

        {pendingOrder && (
          <section className="mb-8 rounded-2xl border border-[#e8e5de] bg-white p-6">
            <h2 className="text-xl font-black">Order #{pendingOrder.orderId} created</h2>
            <p className="mt-2 text-sm text-[#687080]">
              Amount: {money(pendingOrder.totalAmount)}. Choose a simulated payment result.
              This is a project demonstration, not a real payment.
            </p>

            {payment ? (
              <div className="mt-5">
                <div className={`flex items-center gap-2 font-bold ${
                  payment.status === 'SUCCESS' ? 'text-green-700' : 'text-red-600'
                }`}>
                  {payment.status === 'SUCCESS'
                    ? <CheckCircle size={22} />
                    : <XCircle size={22} />}
                  Payment {payment.status}
                </div>
                <p className="mt-2 text-sm text-[#687080]">
                  Order status: {pendingOrder.status}
                </p>
                <button
                  onClick={() => navigate('/orders')}
                  className="mt-5 rounded-xl bg-[#172033] px-6 py-3 text-sm font-bold text-white hover:bg-[#e87942]"
                >
                  View My Orders
                </button>
              </div>
            ) : (
              <div className="mt-5 flex flex-wrap gap-3">
                <button
                  disabled={busy}
                  onClick={() => handlePayment(true)}
                  className="flex items-center gap-2 rounded-xl bg-green-700 px-5 py-3 text-sm font-bold text-white disabled:opacity-50"
                >
                  <CreditCard size={17} /> Simulate Successful Payment
                </button>
                <button
                  disabled={busy}
                  onClick={() => handlePayment(false)}
                  className="rounded-xl border border-red-200 px-5 py-3 text-sm font-bold text-red-600 disabled:opacity-50"
                >
                  Simulate Failed Payment
                </button>
              </div>
            )}
          </section>
        )}

        {cart.items.length === 0 ? (
          <div className="rounded-3xl bg-white px-6 py-16 text-center shadow-sm">
            <ShoppingBag className="mx-auto text-[#b0a99e]" size={48} />
            <h2 className="mt-5 text-xl font-black">Your cart is empty</h2>
            <p className="mt-2 text-sm text-[#858b96]">
              Discover books and add your favourites.
            </p>
            <Link
              to="/"
              className="mt-6 inline-block rounded-xl bg-[#172033] px-6 py-3 text-sm font-bold text-white hover:bg-[#e87942]"
            >
              Explore Books
            </Link>
          </div>
        ) : (
          <div className="grid items-start gap-8 lg:grid-cols-[1fr_340px]">
            <section className="rounded-2xl bg-white p-5 shadow-sm">
              <div className="mb-5 flex items-center justify-between">
                <h2 className="font-black">Your Items ({cart.totalItems})</h2>
                <button
                  disabled={busy}
                  onClick={handleClearCart}
                  className="text-xs font-bold text-red-600 hover:underline"
                >
                  Clear cart
                </button>
              </div>

              <div className="divide-y divide-[#eeece6]">
                {cart.items.map((item) => (
                  <article key={item.cartItemId} className="flex flex-wrap items-center gap-4 py-5">
                    <div className="flex h-20 w-16 shrink-0 items-center justify-center rounded-lg bg-[#e2eaf4]">
                      <ShoppingBag className="text-[#687080]" />
                    </div>

                    <div className="min-w-0 flex-1">
                      <h3 className="font-bold">{item.title}</h3>
                      <p className="mt-1 text-xs text-[#858b96]">{item.author}</p>
                      <p className="mt-2 text-sm font-bold">{money(item.price)}</p>
                    </div>

                    <div className="flex items-center gap-3 rounded-lg border border-[#e8e5de] p-1">
                      <button
                        disabled={busy || item.quantity <= 1}
                        onClick={() => changeQuantity(item.cartItemId, item.quantity - 1)}
                        className="p-1 disabled:opacity-30"
                        aria-label="Decrease quantity"
                      >
                        <Minus size={15} />
                      </button>
                      <span className="min-w-5 text-center text-sm font-bold">{item.quantity}</span>
                      <button
                        disabled={busy}
                        onClick={() => changeQuantity(item.cartItemId, item.quantity + 1)}
                        className="p-1 disabled:opacity-30"
                        aria-label="Increase quantity"
                      >
                        <Plus size={15} />
                      </button>
                    </div>

                    <div className="w-24 text-right">
                      <p className="font-black">{money(item.subtotal)}</p>
                      <button
                        disabled={busy}
                        onClick={() => deleteItem(item.cartItemId)}
                        className="mt-2 text-xs text-red-600 hover:underline"
                      >
                        <Trash2 className="mr-1 inline" size={13} /> Remove
                      </button>
                    </div>
                  </article>
                ))}
              </div>
            </section>

            <aside className="rounded-2xl bg-white p-6 shadow-sm">
              <h2 className="text-lg font-black">Order Summary</h2>
              <div className="mt-6 flex justify-between text-sm text-[#687080]">
                <span>Total items</span>
                <span>{cart.totalItems}</span>
              </div>
              <div className="mt-4 flex justify-between border-t border-[#eeece6] pt-5">
                <span className="font-bold">Total amount</span>
                <span className="text-xl font-black">{money(cart.totalPrice)}</span>
              </div>
              <button
                disabled={busy || cart.items.length === 0}
                onClick={handleCheckout}
                className="mt-7 w-full rounded-xl bg-[#172033] px-5 py-4 text-sm font-bold text-white transition hover:bg-[#e87942] disabled:opacity-50"
              >
                {busy ? 'Please wait...' : 'Proceed to Checkout'}
              </button>
              <p className="mt-3 text-center text-xs text-[#858b96]">
                Order placement uses your available book stock.
              </p>
            </aside>
          </div>
        )}
      </main>
    </div>
  )
}
