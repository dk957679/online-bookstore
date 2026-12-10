
import { useEffect, useState, type FormEvent } from 'react'
import { Link } from 'react-router-dom'
import {
  BookOpen,
  ArrowLeft, RefreshCw, Package, AlertTriangle,
  TrendingUp, IndianRupee, ShoppingCart, Users,
  Save, Search, Activity
} from 'lucide-react'
import api from '../services/api'

type Tab = 'inventory' | 'reports'

type Overview = {
  totalBooks: number
  totalStockUnits: number
  lowStockBooks: number
  outOfStockBooks: number
}

type Book = {
  id: number
  title: string
  author: string
  stockQuantity: number
}

type LowStockBook = {
  bookId: number
  title: string
  author: string
  availableStock: number
  lowStockThreshold: number
}

type Movement = {
  movementId: number
  bookId: number
  bookTitle: string
  movementType: string
  quantity: number
  previousStock: number
  newStock: number
  reason: string
  referenceOrderId?: number | null
  createdAt: string
}

type Alert = {
  alertId: number
  bookId: number
  bookTitle: string
  message: string
  status: string
  createdAt: string
  resolvedAt?: string | null
}

type PageData<T> = {
  content: T[]
  totalElements?: number
  totalPages?: number
  number?: number
  size?: number
}

type Summary = {
  totalRevenue: number
  totalOrders: number
  confirmedOrders: number
  pendingOrders: number
  cancelledOrders: number
  successfulPayments: number
  failedPayments: number
  totalCustomers: number
  totalBooks: number
}

type TopBook = {
  bookId: number
  bookTitle: string
  unitsSold: number
  revenue: number
}

const today = new Date().toLocaleDateString('en-CA')
const previousMonth = new Date()
previousMonth.setDate(previousMonth.getDate() - 30)
const thirtyDaysAgo = previousMonth.toLocaleDateString('en-CA')

function getList<T>(data: T[] | PageData<T> | undefined): T[] {
  if (Array.isArray(data)) return data
  if (data && Array.isArray(data.content)) return data.content
  return []
}

function money(value: number) {
  return `₹${Number(value || 0).toLocaleString('en-IN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  })}`
}

function Metric({
  title,
  value,
  icon: Icon,
  color = 'text-[#e87942]',
}: {
  title: string
  value: string | number
  icon: typeof Package
  color?: string
}) {
  return (
    <div className="rounded-2xl border border-[#eeece6] bg-white p-5">
      <div className="flex items-center justify-between">
        <p className="text-sm text-[#687080]">{title}</p>
        <Icon size={22} className={color} />
      </div>
      <p className="mt-4 text-2xl font-black">{value}</p>
    </div>
  )
}

export default function AdminOperations() {
  const [tab, setTab] = useState<Tab>('inventory')
  const [loading, setLoading] = useState(false)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  // Inventory state
  const [overview, setOverview] = useState<Overview | null>(null)
  const [books, setBooks] = useState<Book[]>([])
  const [lowStock, setLowStock] = useState<LowStockBook[]>([])
  const [movements, setMovements] = useState<Movement[]>([])
  const [alerts, setAlerts] = useState<Alert[]>([])
  const [selectedBookId, setSelectedBookId] = useState('')
  const [quantity, setQuantity] = useState('')
  const [movementType, setMovementType] = useState<'ADD' | 'REMOVE'>('ADD')
  const [reason, setReason] = useState('')
  const [thresholds, setThresholds] = useState<Record<number, string>>({})
  const [bookSearch, setBookSearch] = useState('')

  // Reports state
  const [from, setFrom] = useState(thirtyDaysAgo)
  const [to, setTo] = useState(today)
  const [summary, setSummary] = useState<Summary | null>(null)
  const [topBooks, setTopBooks] = useState<TopBook[]>([])

  function handleError(err: any, fallback: string) {
    setError(
      err.response?.data?.message ||
      err.response?.data?.error ||
      fallback
    )
  }

  async function loadInventory() {
    const [overviewResponse, booksResponse, lowResponse, movementResponse, alertResponse] =
      await Promise.all([
        api.get('/admin/inventory/overview'),
        api.get('/books'),
        api.get('/admin/inventory/low-stock'),
        api.get('/admin/inventory/movements/page', {
          params: { page: 0, size: 20 },
        }),
        api.get('/admin/inventory/alerts/page', {
          params: { page: 0, size: 20 },
        }),
      ])

    setOverview(overviewResponse.data)
    setBooks(getList<Book>(booksResponse.data))
    setLowStock(getList<LowStockBook>(lowResponse.data))
    setMovements(getList<Movement>(movementResponse.data))
    setAlerts(getList<Alert>(alertResponse.data))
  }

  async function loadReports() {
    if (!from || !to) {
      setError('Please select both report dates.')
      return
    }

    if (from > to) {
      setError('The From date cannot be later than the To date.')
      return
    }

    const [summaryResponse, topResponse] = await Promise.all([
      api.get('/admin/analytics/summary', {
        params: { from, to },
      }),
      api.get('/admin/analytics/top-selling-books', {
        params: { from, to, limit: 10 },
      }),
    ])

    setSummary(summaryResponse.data)
    setTopBooks(getList<TopBook>(topResponse.data))
  }

  async function refreshData() {
    try {
      setLoading(true)
      setError('')
      setSuccess('')

      if (tab === 'inventory') {
        await loadInventory()
      } else {
        await loadReports()
      }
    } catch (err: any) {
      handleError(err, 'Unable to load information. Check your admin login and backend.')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    refreshData()
  }, [tab])

  async function adjustStock(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()

    const bookId = Number(selectedBookId)
    const enteredQuantity = Number(quantity)

    if (!bookId || !Number.isInteger(enteredQuantity) || enteredQuantity <= 0) {
      setError('Select a book and enter a positive whole-number quantity.')
      return
    }

    if (!reason.trim()) {
      setError('Please provide a reason for the stock adjustment.')
      return
    }

    const signedQuantity =
      movementType === 'ADD' ? enteredQuantity : -enteredQuantity

    try {
      setSaving(true)
      setError('')
      setSuccess('')

      const response = await api.patch(
        `/admin/inventory/books/${bookId}/stock`,
        {
          quantity: signedQuantity,
          reason: reason.trim(),
        },
      )

      setSuccess(
        `Stock updated for ${response.data.bookTitle}. Previous: ${response.data.previousStock}, New: ${response.data.newStock}.`
      )

      setQuantity('')
      setReason('')
      await loadInventory()
    } catch (err: any) {
      handleError(err, 'Unable to adjust stock. Check available stock and quantity.')
    } finally {
      setSaving(false)
    }
  }

  async function updateThreshold(bookId: number) {
    const value = Number(thresholds[bookId])

    if (!Number.isInteger(value) || value < 0) {
      setError('Low-stock threshold must be a non-negative whole number.')
      return
    }

    try {
      setSaving(true)
      setError('')
      setSuccess('')

      await api.patch(
        `/admin/inventory/books/${bookId}/low-stock-threshold`,
        { lowStockThreshold: value },
      )

      setSuccess('Low-stock threshold updated successfully.')
      await loadInventory()
    } catch (err: any) {
      handleError(err, 'Unable to update low-stock threshold.')
    } finally {
      setSaving(false)
    }
  }

  async function scanAlerts() {
    try {
      setSaving(true)
      setError('')
      setSuccess('')

      const response = await api.post('/admin/inventory/alerts/scan')

      setSuccess(
        `Alert scan completed. Books scanned: ${response.data.scannedBooks}. Open alerts: ${response.data.openAlerts}.`
      )

      await loadInventory()
    } catch (err: any) {
      handleError(err, 'Unable to scan inventory alerts.')
    } finally {
      setSaving(false)
    }
  }

  const filteredBooks = books.filter((book) => {
    const value = bookSearch.toLowerCase().trim()
    return (
      book.title.toLowerCase().includes(value) ||
      book.author.toLowerCase().includes(value)
    )
  })

  return (
    <div className="min-h-screen bg-[#faf9f6] text-[#172033]">
      <header className="border-b border-[#eeece6] bg-white px-5 py-5">
        <div className="mx-auto flex max-w-7xl items-center justify-between">
          <Link to="/" className="text-2xl font-black">
            Book<span className="text-[#e87942]">Nest</span>
          </Link>

          <Link
            to="/admin/dashboard"
            className="flex items-center gap-2 text-sm font-bold text-[#687080] hover:text-[#e87942]"
          >
            <ArrowLeft size={17} /> Admin Dashboard
          </Link>
        </div>
      </header>

      <main className="mx-auto max-w-7xl px-5 py-10">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div>
            <p className="text-xs font-bold uppercase tracking-widest text-[#e87942]">
              BookNest Administration
            </p>
            <h1 className="mt-2 text-3xl font-black">Inventory & Reports</h1>
            <p className="mt-2 text-sm text-[#858b96]">
              Monitor stock, manage alerts and analyse store performance.
            </p>
          </div>

          <button
            onClick={refreshData}
            disabled={loading}
            className="flex items-center gap-2 rounded-xl border border-[#e8e5de] bg-white px-4 py-3 text-sm font-bold disabled:opacity-50"
          >
            <RefreshCw size={16} /> Refresh
          </button>
        </div>

        <div className="mt-8 flex gap-2 rounded-2xl bg-white p-2 shadow-sm">
          <button
            onClick={() => setTab('inventory')}
            className={`flex items-center gap-2 rounded-xl px-5 py-3 text-sm font-bold ${
              tab === 'inventory'
                ? 'bg-[#172033] text-white'
                : 'text-[#687080] hover:bg-[#faf9f6]'
            }`}
          >
            <Package size={17} /> Inventory
          </button>

          <button
            onClick={() => setTab('reports')}
            className={`flex items-center gap-2 rounded-xl px-5 py-3 text-sm font-bold ${
              tab === 'reports'
                ? 'bg-[#172033] text-white'
                : 'text-[#687080] hover:bg-[#faf9f6]'
            }`}
          >
            <TrendingUp size={17} /> Sales Reports
          </button>
        </div>

        {error && (
          <div className="mt-5 rounded-xl bg-red-50 p-4 text-sm text-red-700">
            {error}
          </div>
        )}

        {success && (
          <div className="mt-5 rounded-xl bg-green-50 p-4 text-sm text-green-700">
            {success}
          </div>
        )}

        {loading ? (
          <div className="py-16 text-center text-[#687080]">
            Loading information...
          </div>
        ) : (
          <>
            {tab === 'inventory' && (
              <>
                <section className="mt-6 grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
                  <Metric
                    title="Total Books"
                    value={overview?.totalBooks ?? 0}
                    icon={BookOpen}
                  />
                  <Metric
                    title="Total Stock Units"
                    value={overview?.totalStockUnits ?? 0}
                    icon={Package}
                  />
                  <Metric
                    title="Low-stock Books"
                    value={overview?.lowStockBooks ?? 0}
                    icon={AlertTriangle}
                    color="text-amber-600"
                  />
                  <Metric
                    title="Out of Stock"
                    value={overview?.outOfStockBooks ?? 0}
                    icon={Activity}
                    color="text-red-600"
                  />
                </section>

                <section className="mt-6 grid items-start gap-6 lg:grid-cols-[360px_1fr]">
                  <form
                    onSubmit={adjustStock}
                    className="rounded-2xl border border-[#eeece6] bg-white p-6"
                  >
                    <h2 className="text-lg font-black">Adjust Stock</h2>
                    <p className="mt-1 text-xs text-[#858b96]">
                      Record incoming or outgoing inventory.
                    </p>

                    <label className="mt-5 block text-sm font-semibold">
                      Select Book
                      <select
                        required
                        value={selectedBookId}
                        onChange={(event) => setSelectedBookId(event.target.value)}
                        className="mt-2 w-full rounded-xl border border-[#e8e5de] bg-white px-4 py-3 font-normal outline-none focus:border-[#e87942]"
                      >
                        <option value="">Choose a book</option>
                        {books.map((book) => (
                          <option key={book.id} value={book.id}>
                            {book.title} (Stock: {book.stockQuantity})
                          </option>
                        ))}
                      </select>
                    </label>

                    <label className="mt-4 block text-sm font-semibold">
                      Adjustment Type
                      <select
                        value={movementType}
                        onChange={(event) =>
                          setMovementType(event.target.value as 'ADD' | 'REMOVE')
                        }
                        className="mt-2 w-full rounded-xl border border-[#e8e5de] bg-white px-4 py-3 font-normal outline-none focus:border-[#e87942]"
                      >
                        <option value="ADD">Add stock</option>
                        <option value="REMOVE">Remove stock</option>
                      </select>
                    </label>

                    <label className="mt-4 block text-sm font-semibold">
                      Quantity
                      <input
                        required
                        type="number"
                        min="1"
                        step="1"
                        value={quantity}
                        onChange={(event) => setQuantity(event.target.value)}
                        className="mt-2 w-full rounded-xl border border-[#e8e5de] px-4 py-3 font-normal outline-none focus:border-[#e87942]"
                        placeholder="Enter quantity"
                      />
                    </label>

                    <label className="mt-4 block text-sm font-semibold">
                      Reason
                      <textarea
                        required
                        rows={3}
                        value={reason}
                        onChange={(event) => setReason(event.target.value)}
                        className="mt-2 w-full rounded-xl border border-[#e8e5de] px-4 py-3 font-normal outline-none focus:border-[#e87942]"
                        placeholder="Example: New stock received"
                      />
                    </label>

                    <button
                      disabled={saving}
                      className="mt-6 flex w-full items-center justify-center gap-2 rounded-xl bg-[#172033] px-5 py-3.5 text-sm font-bold text-white hover:bg-[#e87942] disabled:opacity-50"
                    >
                      <Save size={17} />
                      {saving ? 'Saving...' : 'Update Inventory'}
                    </button>
                  </form>

                  <div className="rounded-2xl border border-[#eeece6] bg-white p-5">
                    <div className="flex flex-wrap items-center justify-between gap-3">
                      <div>
                        <h2 className="font-black">Low-stock Monitoring</h2>
                        <p className="mt-1 text-xs text-[#858b96]">
                          Update the minimum stock level for each book.
                        </p>
                      </div>
                      <span className="rounded-full bg-amber-50 px-3 py-2 text-xs font-bold text-amber-700">
                        {lowStock.length} low-stock books
                      </span>
                    </div>

                    <div className="mt-5 overflow-x-auto">
                      <table className="w-full min-w-[570px] text-left text-sm">
                        <thead className="bg-[#faf9f6] text-xs uppercase text-[#858b96]">
                          <tr>
                            <th className="p-3">Book</th>
                            <th className="p-3">Available</th>
                            <th className="p-3">Threshold</th>
                            <th className="p-3">Update</th>
                          </tr>
                        </thead>
                        <tbody className="divide-y divide-[#eeece6]">
                          {lowStock.map((book) => (
                            <tr key={book.bookId}>
                              <td className="p-3">
                                <p className="font-bold">{book.title}</p>
                                <p className="mt-1 text-xs text-[#858b96]">{book.author}</p>
                              </td>
                              <td className="p-3 font-bold text-amber-700">
                                {book.availableStock}
                              </td>
                              <td className="p-3">
                                <input
                                  type="number"
                                  min="0"
                                  value={
                                    thresholds[book.bookId] ??
                                    String(book.lowStockThreshold)
                                  }
                                  onChange={(event) =>
                                    setThresholds({
                                      ...thresholds,
                                      [book.bookId]: event.target.value,
                                    })
                                  }
                                  className="w-20 rounded-lg border border-[#e8e5de] px-2 py-2"
                                />
                              </td>
                              <td className="p-3">
                                <button
                                  disabled={saving}
                                  onClick={() => updateThreshold(book.bookId)}
                                  className="rounded-lg bg-[#172033] p-2 text-white hover:bg-[#e87942] disabled:opacity-50"
                                  title="Save threshold"
                                >
                                  <Save size={15} />
                                </button>
                              </td>
                            </tr>
                          ))}
                          {lowStock.length === 0 && (
                            <tr>
                              <td colSpan={4} className="p-8 text-center text-[#858b96]">
                                No low-stock books currently.
                              </td>
                            </tr>
                          )}
                        </tbody>
                      </table>
                    </div>
                  </div>
                </section>

                <section className="mt-6 rounded-2xl border border-[#eeece6] bg-white p-5">
                  <div className="flex flex-wrap items-center justify-between gap-3">
                    <div>
                      <h2 className="font-black">Inventory Alert History</h2>
                      <p className="mt-1 text-xs text-[#858b96]">
                        Scan stock levels and review generated alerts.
                      </p>
                    </div>
                    <button
                      disabled={saving}
                      onClick={scanAlerts}
                      className="rounded-xl bg-[#172033] px-4 py-3 text-xs font-bold text-white hover:bg-[#e87942] disabled:opacity-50"
                    >
                      Scan Inventory Alerts
                    </button>
                  </div>

                  <div className="mt-5 space-y-3">
                    {alerts.map((alert) => (
                      <article
                        key={alert.alertId}
                        className="flex flex-wrap items-center justify-between gap-3 rounded-xl bg-[#faf9f6] p-4"
                      >
                        <div>
                          <p className="font-bold">{alert.bookTitle}</p>
                          <p className="mt-1 text-sm text-[#687080]">{alert.message}</p>
                          <p className="mt-1 text-xs text-[#858b96]">
                            {alert.createdAt
                              ? new Date(alert.createdAt).toLocaleString()
                              : ''}
                          </p>
                        </div>
                        <span className="rounded-full bg-amber-100 px-3 py-1.5 text-xs font-bold text-amber-800">
                          {alert.status}
                        </span>
                      </article>
                    ))}
                    {alerts.length === 0 && (
                      <p className="py-8 text-center text-sm text-[#858b96]">
                        No inventory alerts found.
                      </p>
                    )}
                  </div>
                </section>

                <section className="mt-6 rounded-2xl border border-[#eeece6] bg-white p-5">
                  <h2 className="font-black">Recent Stock Movements</h2>
                  <p className="mt-1 text-xs text-[#858b96]">
                    Latest inventory additions and removals.
                  </p>

                  <div className="mt-5 overflow-x-auto">
                    <table className="w-full min-w-[750px] text-left text-sm">
                      <thead className="bg-[#faf9f6] text-xs uppercase text-[#858b96]">
                        <tr>
                          <th className="p-3">Book</th>
                          <th className="p-3">Type</th>
                          <th className="p-3">Quantity</th>
                          <th className="p-3">Previous</th>
                          <th className="p-3">New Stock</th>
                          <th className="p-3">Reason</th>
                          <th className="p-3">Date</th>
                        </tr>
                      </thead>
                      <tbody className="divide-y divide-[#eeece6]">
                        {movements.map((movement) => (
                          <tr key={movement.movementId}>
                            <td className="p-3 font-bold">{movement.bookTitle}</td>
                            <td className="p-3">{movement.movementType}</td>
                            <td className="p-3">{movement.quantity}</td>
                            <td className="p-3">{movement.previousStock}</td>
                            <td className="p-3 font-bold">{movement.newStock}</td>
                            <td className="p-3">{movement.reason}</td>
                            <td className="p-3 text-xs">
                              {movement.createdAt
                                ? new Date(movement.createdAt).toLocaleDateString()
                                : ''}
                            </td>
                          </tr>
                        ))}
                        {movements.length === 0 && (
                          <tr>
                            <td colSpan={7} className="p-8 text-center text-[#858b96]">
                              No stock movements found.
                            </td>
                          </tr>
                        )}
                      </tbody>
                    </table>
                  </div>
                </section>

                <section className="mt-6 rounded-2xl border border-[#eeece6] bg-white p-5">
                  <div className="flex flex-wrap items-center justify-between gap-3">
                    <div>
                      <h2 className="font-black">All Books – Stock Search</h2>
                      <p className="mt-1 text-xs text-[#858b96]">
                        Search the catalogue to check current stock.
                      </p>
                    </div>
                    <div className="flex items-center gap-2 rounded-xl border border-[#e8e5de] px-3">
                      <Search size={16} className="text-[#858b96]" />
                      <input
                        value={bookSearch}
                        onChange={(event) => setBookSearch(event.target.value)}
                        placeholder="Search books..."
                        className="w-40 py-2.5 text-sm outline-none"
                      />
                    </div>
                  </div>

                  <div className="mt-4 grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
                    {filteredBooks.map((book) => (
                      <div key={book.id} className="rounded-xl bg-[#faf9f6] p-4">
                        <p className="font-bold">{book.title}</p>
                        <p className="mt-1 text-xs text-[#858b96]">{book.author}</p>
                        <p className="mt-3 text-sm font-bold">
                          Stock: {book.stockQuantity}
                        </p>
                      </div>
                    ))}
                  </div>
                </section>
              </>
            )}

            {tab === 'reports' && (
              <>
                <section className="mt-6 rounded-2xl border border-[#eeece6] bg-white p-6">
                  <h2 className="text-lg font-black">Report Date Range</h2>
                  <div className="mt-5 flex flex-wrap items-end gap-4">
                    <label className="text-sm font-semibold">
                      From
                      <input
                        type="date"
                        value={from}
                        max={to}
                        onChange={(event) => setFrom(event.target.value)}
                        className="mt-2 block rounded-xl border border-[#e8e5de] px-4 py-3 font-normal"
                      />
                    </label>
                    <label className="text-sm font-semibold">
                      To
                      <input
                        type="date"
                        value={to}
                        min={from}
                        max={today}
                        onChange={(event) => setTo(event.target.value)}
                        className="mt-2 block rounded-xl border border-[#e8e5de] px-4 py-3 font-normal"
                      />
                    </label>
                    <button
                      disabled={loading}
                      onClick={refreshData}
                      className="rounded-xl bg-[#172033] px-6 py-3 text-sm font-bold text-white hover:bg-[#e87942] disabled:opacity-50"
                    >
                      Generate Report
                    </button>
                  </div>
                </section>

                {summary && (
                  <>
                    <section className="mt-6 grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
                      <Metric
                        title="Total Revenue"
                        value={money(summary.totalRevenue)}
                        icon={IndianRupee}
                      />
                      <Metric
                        title="Total Orders"
                        value={summary.totalOrders}
                        icon={ShoppingCart}
                      />
                      <Metric
                        title="Confirmed Orders"
                        value={summary.confirmedOrders}
                        icon={TrendingUp}
                        color="text-green-700"
                      />
                      <Metric
                        title="Total Customers"
                        value={summary.totalCustomers}
                        icon={Users}
                      />
                      <Metric
                        title="Pending Orders"
                        value={summary.pendingOrders}
                        icon={Activity}
                        color="text-amber-600"
                      />
                      <Metric
                        title="Cancelled Orders"
                        value={summary.cancelledOrders}
                        icon={Activity}
                        color="text-red-600"
                      />
                      <Metric
                        title="Successful Payments"
                        value={summary.successfulPayments}
                        icon={TrendingUp}
                        color="text-green-700"
                      />
                      <Metric
                        title="Failed Payments"
                        value={summary.failedPayments}
                        icon={Activity}
                        color="text-red-600"
                      />
                    </section>

                    <section className="mt-6 rounded-2xl border border-[#eeece6] bg-white p-6">
                      <div>
                        <h2 className="text-lg font-black">Top-Selling Books</h2>
                        <p className="mt-1 text-xs text-[#858b96]">
                          Best-performing books for the selected period.
                        </p>
                      </div>

                      {topBooks.length === 0 ? (
                        <p className="py-12 text-center text-sm text-[#858b96]">
                          No book sales found for this period.
                        </p>
                      ) : (
                        <div className="mt-6 space-y-5">
                          {topBooks.map((book, index) => {
                            const maxUnits = Math.max(
                              ...topBooks.map((item) => Number(item.unitsSold || 0)),
                              1,
                            )
                            const percentage =
                              (Number(book.unitsSold) / maxUnits) * 100

                            return (
                              <div key={book.bookId}>
                                <div className="flex flex-wrap items-center justify-between gap-2">
                                  <div>
                                    <p className="font-bold">
                                      {index + 1}. {book.bookTitle}
                                    </p>
                                    <p className="mt-1 text-xs text-[#858b96]">
                                      {book.unitsSold} units sold
                                    </p>
                                  </div>
                                  <p className="font-black">{money(book.revenue)}</p>
                                </div>
                                <div className="mt-3 h-2 overflow-hidden rounded-full bg-[#f0eee8]">
                                  <div
                                    className="h-full rounded-full bg-[#e87942]"
                                    style={{ width: `${percentage}%` }}
                                  />
                                </div>
                              </div>
                            )
                          })}
                        </div>
                      )}
                    </section>
                  </>
                )}
              </>
            )}
          </>
        )}
      </main>
    </div>
  )
}

