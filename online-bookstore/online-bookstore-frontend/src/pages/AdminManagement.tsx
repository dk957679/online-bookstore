
import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import {
  ArrowLeft, BookOpen, Tags, ClipboardList, Plus,
  Pencil, Trash2, RefreshCw, Save, X
} from 'lucide-react'
import api from '../services/api'

type Category = {
  id: number
  name: string
  description: string
}

type Book = {
  id: number
  title: string
  author: string
  isbn: string
  price: number
  stockQuantity: number
  category?: { id: number; name: string } | null
}

type OrderItem = {
  orderItemId: number
  bookId: number
  bookTitle: string
  bookAuthor: string
  unitPrice: number
  quantity: number
  subtotal: number
}

type Order = {
  orderId: number
  userId: number
  customerName: string
  items: OrderItem[]
  totalItems: number
  totalAmount: number
  status: string
  createdAt: string
}

type Tab = 'books' | 'categories' | 'orders'

const emptyBook = {
  title: '',
  author: '',
  isbn: '',
  price: '',
  stockQuantity: '',
  categoryId: '',
}

const emptyCategory = {
  name: '',
  description: '',
}

export default function AdminManagement() {
  const [activeTab, setActiveTab] = useState<Tab>('books')
  const [books, setBooks] = useState<Book[]>([])
  const [categories, setCategories] = useState<Category[]>([])
  const [orders, setOrders] = useState<Order[]>([])

  const [bookForm, setBookForm] = useState(emptyBook)
  const [categoryForm, setCategoryForm] = useState(emptyCategory)

  const [editingBookId, setEditingBookId] = useState<number | null>(null)
  const [editingCategoryId, setEditingCategoryId] = useState<number | null>(null)

  const [loading, setLoading] = useState(false)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  const money = (amount: number) =>
    `₹${Number(amount || 0).toFixed(2)}`

  function showError(err: any, fallback: string) {
    setError(
      err.response?.data?.message ||
      err.response?.data?.error ||
      fallback
    )
  }

  async function loadBooks() {
    const response = await api.get('/books')
    setBooks(Array.isArray(response.data) ? response.data : response.data.content ?? [])
  }

  async function loadCategories() {
    const response = await api.get('/categories')
    setCategories(Array.isArray(response.data) ? response.data : response.data.content ?? [])
  }

  async function loadOrders() {
    const response = await api.get('/admin/orders')
    setOrders(Array.isArray(response.data) ? response.data : response.data.content ?? [])
  }

  async function loadAll() {
    try {
      setLoading(true)
      setError('')
      await Promise.all([loadBooks(), loadCategories(), loadOrders()])
    } catch (err: any) {
      showError(err, 'Unable to load admin data. Check your admin login and backend.')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    loadAll()
  }, [])

  function resetBookForm() {
    setBookForm(emptyBook)
    setEditingBookId(null)
  }

  function resetCategoryForm() {
    setCategoryForm(emptyCategory)
    setEditingCategoryId(null)
  }

  function startEditBook(book: Book) {
    setEditingBookId(book.id)
    setBookForm({
      title: book.title,
      author: book.author,
      isbn: book.isbn,
      price: String(book.price),
      stockQuantity: String(book.stockQuantity),
      categoryId: String(book.category?.id ?? ''),
    })
    setError('')
    setSuccess('')
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  async function saveBook(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault()

    if (!bookForm.categoryId) {
      setError('Please select a book category.')
      return
    }

    try {
      setSaving(true)
      setError('')
      setSuccess('')

      const payload = {
        title: bookForm.title.trim(),
        author: bookForm.author.trim(),
        isbn: bookForm.isbn.trim(),
        price: Number(bookForm.price),
        stockQuantity: Number(bookForm.stockQuantity),
        categoryId: Number(bookForm.categoryId),
      }

      if (editingBookId) {
        await api.put(`/books/${editingBookId}`, payload)
        setSuccess('Book updated successfully.')
      } else {
        await api.post('/books', payload)
        setSuccess('Book added successfully.')
      }

      resetBookForm()
      await loadBooks()
    } catch (err: any) {
      showError(err, 'Unable to save the book. Please check the entered details.')
    } finally {
      setSaving(false)
    }
  }

  async function deleteBook(bookId: number) {
    if (!window.confirm('Are you sure you want to delete this book?')) return

    try {
      setError('')
      setSuccess('')
      await api.delete(`/books/${bookId}`)
      setSuccess('Book deleted successfully.')
      await loadBooks()
    } catch (err: any) {
      showError(err, 'Unable to delete this book.')
    }
  }

  async function saveCategory(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault()

    try {
      setSaving(true)
      setError('')
      setSuccess('')

      const payload = {
        name: categoryForm.name.trim(),
        description: categoryForm.description.trim(),
      }

      if (editingCategoryId) {
        await api.put(`/categories/${editingCategoryId}`, payload)
        setSuccess('Category updated successfully.')
      } else {
        await api.post('/categories', payload)
        setSuccess('Category created successfully.')
      }

      resetCategoryForm()
      await loadCategories()
      await loadBooks()
    } catch (err: any) {
      showError(err, 'Unable to save category.')
    } finally {
      setSaving(false)
    }
  }

  function startEditCategory(category: Category) {
    setEditingCategoryId(category.id)
    setCategoryForm({
      name: category.name,
      description: category.description ?? '',
    })
    setError('')
    setSuccess('')
  }

  async function deleteCategory(categoryId: number) {
    if (!window.confirm('Delete this category? Make sure no books are using it.')) return

    try {
      setError('')
      setSuccess('')
      await api.delete(`/categories/${categoryId}`)
      setSuccess('Category deleted successfully.')
      await loadCategories()
    } catch (err: any) {
      showError(err, 'Unable to delete category. It may still be assigned to books.')
    }
  }

  async function updateOrderStatus(orderId: number, status: string) {
    const newStatus = status.trim().toUpperCase()

    if (!newStatus) {
      setError('Enter a valid order status.')
      return
    }

    try {
      setError('')
      setSuccess('')

      await api.patch(`/admin/orders/${orderId}/status`, {
        status: newStatus,
      })

      setSuccess(`Order #${orderId} status updated.`)
      await loadOrders()
    } catch (err: any) {
      showError(err, 'Unable to update order status. Check the allowed status values.')
    }
  }

  const tabs = [
    { id: 'books' as Tab, label: 'Books', icon: BookOpen },
    { id: 'categories' as Tab, label: 'Categories', icon: Tags },
    { id: 'orders' as Tab, label: 'Orders', icon: ClipboardList },
  ]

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
            <h1 className="mt-2 text-3xl font-black">Store Management</h1>
            <p className="mt-2 text-sm text-[#858b96]">
              Manage books, categories and customer orders.
            </p>
          </div>

          <button
            onClick={loadAll}
            disabled={loading}
            className="flex items-center gap-2 rounded-xl border border-[#e8e5de] bg-white px-4 py-3 text-sm font-bold hover:border-[#e87942] disabled:opacity-50"
          >
            <RefreshCw size={16} /> Refresh
          </button>
        </div>

        <div className="mt-8 grid grid-cols-1 gap-4 sm:grid-cols-3">
          {[
            { label: 'Total Books', value: books.length, icon: BookOpen },
            { label: 'Categories', value: categories.length, icon: Tags },
            { label: 'Orders', value: orders.length, icon: ClipboardList },
          ].map((item) => (
            <div key={item.label} className="rounded-2xl border border-[#eeece6] bg-white p-5">
              <div className="flex items-center justify-between">
                <p className="text-sm text-[#687080]">{item.label}</p>
                <item.icon className="text-[#e87942]" size={21} />
              </div>
              <p className="mt-3 text-3xl font-black">{item.value}</p>
            </div>
          ))}
        </div>

        <div className="mt-8 flex flex-wrap gap-2 rounded-2xl bg-white p-2 shadow-sm">
          {tabs.map((tab) => (
            <button
              key={tab.id}
              onClick={() => {
                setActiveTab(tab.id)
                setError('')
                setSuccess('')
              }}
              className={`flex items-center gap-2 rounded-xl px-5 py-3 text-sm font-bold transition ${
                activeTab === tab.id
                  ? 'bg-[#172033] text-white'
                  : 'text-[#687080] hover:bg-[#faf9f6]'
              }`}
            >
              <tab.icon size={17} /> {tab.label}
            </button>
          ))}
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
          <div className="py-16 text-center text-[#687080]">Loading management data...</div>
        ) : (
          <>
            {activeTab === 'books' && (
              <section className="mt-6 grid items-start gap-6 lg:grid-cols-[360px_1fr]">
                <form onSubmit={saveBook} className="rounded-2xl border border-[#eeece6] bg-white p-6">
                  <div className="flex items-center justify-between">
                    <h2 className="text-lg font-black">
                      {editingBookId ? 'Edit Book' : 'Add New Book'}
                    </h2>
                    {editingBookId && (
                      <button type="button" onClick={resetBookForm} className="text-[#687080]">
                        <X size={19} />
                      </button>
                    )}
                  </div>

                  <div className="mt-5 space-y-4">
                    <label className="block text-sm font-semibold">
                      Book Title
                      <input required value={bookForm.title}
                        onChange={(e) => setBookForm({ ...bookForm, title: e.target.value })}
                        className="mt-2 w-full rounded-xl border border-[#e8e5de] px-4 py-3 font-normal outline-none focus:border-[#e87942]" />
                    </label>

                    <label className="block text-sm font-semibold">
                      Author
                      <input required value={bookForm.author}
                        onChange={(e) => setBookForm({ ...bookForm, author: e.target.value })}
                        className="mt-2 w-full rounded-xl border border-[#e8e5de] px-4 py-3 font-normal outline-none focus:border-[#e87942]" />
                    </label>

                    <label className="block text-sm font-semibold">
                      ISBN
                      <input required value={bookForm.isbn}
                        onChange={(e) => setBookForm({ ...bookForm, isbn: e.target.value })}
                        className="mt-2 w-full rounded-xl border border-[#e8e5de] px-4 py-3 font-normal outline-none focus:border-[#e87942]" />
                    </label>

                    <div className="grid grid-cols-2 gap-3">
                      <label className="block text-sm font-semibold">
                        Price (₹)
                        <input required type="number" min="0.01" step="0.01"
                          value={bookForm.price}
                          onChange={(e) => setBookForm({ ...bookForm, price: e.target.value })}
                          className="mt-2 w-full rounded-xl border border-[#e8e5de] px-3 py-3 font-normal outline-none focus:border-[#e87942]" />
                      </label>

                      <label className="block text-sm font-semibold">
                        Stock
                        <input required type="number" min="0" step="1"
                          value={bookForm.stockQuantity}
                          onChange={(e) => setBookForm({ ...bookForm, stockQuantity: e.target.value })}
                          className="mt-2 w-full rounded-xl border border-[#e8e5de] px-3 py-3 font-normal outline-none focus:border-[#e87942]" />
                      </label>
                    </div>

                    <label className="block text-sm font-semibold">
                      Category
                      <select required value={bookForm.categoryId}
                        onChange={(e) => setBookForm({ ...bookForm, categoryId: e.target.value })}
                        className="mt-2 w-full rounded-xl border border-[#e8e5de] bg-white px-4 py-3 font-normal outline-none focus:border-[#e87942]">
                        <option value="">Select a category</option>
                        {categories.map((category) => (
                          <option key={category.id} value={category.id}>
                            {category.name}
                          </option>
                        ))}
                      </select>
                    </label>
                  </div>

                  <button disabled={saving || categories.length === 0}
                    className="mt-6 flex w-full items-center justify-center gap-2 rounded-xl bg-[#172033] px-5 py-3.5 text-sm font-bold text-white hover:bg-[#e87942] disabled:opacity-50">
                    <Save size={17} />
                    {saving ? 'Saving...' : editingBookId ? 'Update Book' : 'Add Book'}
                  </button>

                  {categories.length === 0 && (
                    <p className="mt-3 text-xs text-red-600">
                      Create a category before adding a book.
                    </p>
                  )}
                </form>

                <div className="overflow-hidden rounded-2xl border border-[#eeece6] bg-white">
                  <div className="border-b border-[#eeece6] p-5">
                    <h2 className="font-black">Book Catalogue ({books.length})</h2>
                  </div>

                  <div className="overflow-x-auto">
                    <table className="w-full min-w-[700px] text-left text-sm">
                      <thead className="bg-[#faf9f6] text-xs uppercase text-[#858b96]">
                        <tr>
                          <th className="p-4">Book</th>
                          <th className="p-4">Category</th>
                          <th className="p-4">Price</th>
                          <th className="p-4">Stock</th>
                          <th className="p-4">Actions</th>
                        </tr>
                      </thead>
                      <tbody className="divide-y divide-[#eeece6]">
                        {books.map((book) => (
                          <tr key={book.id}>
                            <td className="p-4">
                              <p className="font-bold">{book.title}</p>
                              <p className="mt-1 text-xs text-[#858b96]">{book.author}</p>
                            </td>
                            <td className="p-4">{book.category?.name ?? 'General'}</td>
                            <td className="p-4 font-bold">{money(book.price)}</td>
                            <td className="p-4">{book.stockQuantity}</td>
                            <td className="p-4">
                              <div className="flex gap-2">
                                <button onClick={() => startEditBook(book)}
                                  className="rounded-lg bg-blue-50 p-2 text-blue-700" title="Edit">
                                  <Pencil size={15} />
                                </button>
                                <button onClick={() => deleteBook(book.id)}
                                  className="rounded-lg bg-red-50 p-2 text-red-600" title="Delete">
                                  <Trash2 size={15} />
                                </button>
                              </div>
                            </td>
                          </tr>
                        ))}
                        {books.length === 0 && (
                          <tr><td colSpan={5} className="p-10 text-center text-[#858b96]">No books found.</td></tr>
                        )}
                      </tbody>
                    </table>
                  </div>
                </div>
              </section>
            )}

            {activeTab === 'categories' && (
              <section className="mt-6 grid items-start gap-6 lg:grid-cols-[360px_1fr]">
                <form onSubmit={saveCategory} className="rounded-2xl border border-[#eeece6] bg-white p-6">
                  <div className="flex items-center justify-between">
                    <h2 className="text-lg font-black">
                      {editingCategoryId ? 'Edit Category' : 'Create Category'}
                    </h2>
                    {editingCategoryId && (
                      <button type="button" onClick={resetCategoryForm}>
                        <X size={19} />
                      </button>
                    )}
                  </div>

                  <label className="mt-5 block text-sm font-semibold">
                    Category Name
                    <input required value={categoryForm.name}
                      onChange={(e) => setCategoryForm({ ...categoryForm, name: e.target.value })}
                      className="mt-2 w-full rounded-xl border border-[#e8e5de] px-4 py-3 font-normal outline-none focus:border-[#e87942]" />
                  </label>

                  <label className="mt-4 block text-sm font-semibold">
                    Description
                    <textarea rows={4} value={categoryForm.description}
                      onChange={(e) => setCategoryForm({ ...categoryForm, description: e.target.value })}
                      className="mt-2 w-full rounded-xl border border-[#e8e5de] px-4 py-3 font-normal outline-none focus:border-[#e87942]" />
                  </label>

                  <button disabled={saving}
                    className="mt-6 flex w-full items-center justify-center gap-2 rounded-xl bg-[#172033] px-5 py-3.5 text-sm font-bold text-white hover:bg-[#e87942] disabled:opacity-50">
                    <Plus size={17} />
                    {saving ? 'Saving...' : editingCategoryId ? 'Update Category' : 'Create Category'}
                  </button>
                </form>

                <div className="grid gap-4 sm:grid-cols-2">
                  {categories.map((category) => (
                    <article key={category.id} className="rounded-2xl border border-[#eeece6] bg-white p-5">
                      <div className="flex items-start justify-between">
                        <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-[#f6e6dc] text-[#e87942]">
                          <Tags size={21} />
                        </div>
                        <div className="flex gap-2">
                          <button onClick={() => startEditCategory(category)}
                            className="rounded-lg bg-blue-50 p-2 text-blue-700">
                            <Pencil size={15} />
                          </button>
                          <button onClick={() => deleteCategory(category.id)}
                            className="rounded-lg bg-red-50 p-2 text-red-600">
                            <Trash2 size={15} />
                          </button>
                        </div>
                      </div>
                      <h3 className="mt-5 font-black">{category.name}</h3>
                      <p className="mt-2 min-h-10 text-sm text-[#858b96]">
                        {category.description || 'No description provided.'}
                      </p>
                      <p className="mt-4 text-xs font-bold text-[#e87942]">
                        Category ID: {category.id}
                      </p>
                    </article>
                  ))}
                  {categories.length === 0 && (
                    <div className="rounded-2xl bg-white p-8 text-sm text-[#858b96]">
                      No categories found. Create your first category.
                    </div>
                  )}
                </div>
              </section>
            )}

            {activeTab === 'orders' && (
              <section className="mt-6 overflow-hidden rounded-2xl border border-[#eeece6] bg-white">
                <div className="border-b border-[#eeece6] p-5">
                  <h2 className="font-black">Customer Orders ({orders.length})</h2>
                  <p className="mt-1 text-xs text-[#858b96]">
                    Review orders and update their status.
                  </p>
                </div>

                <div className="overflow-x-auto">
                  <table className="w-full min-w-[850px] text-left text-sm">
                    <thead className="bg-[#faf9f6] text-xs uppercase text-[#858b96]">
                      <tr>
                        <th className="p-4">Order</th>
                        <th className="p-4">Customer</th>
                        <th className="p-4">Items</th>
                        <th className="p-4">Amount</th>
                        <th className="p-4">Current Status</th>
                        <th className="p-4">Update Status</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-[#eeece6]">
                      {orders.map((order) => (
                        <tr key={order.orderId}>
                          <td className="p-4">
                            <p className="font-bold">#{order.orderId}</p>
                            <p className="mt-1 text-xs text-[#858b96]">
                              {order.createdAt ? new Date(order.createdAt).toLocaleDateString() : ''}
                            </p>
                          </td>
                          <td className="p-4">{order.customerName}</td>
                          <td className="p-4">{order.totalItems}</td>
                          <td className="p-4 font-bold">{money(order.totalAmount)}</td>
                          <td className="p-4">
                            <span className="rounded-full bg-[#f2efe8] px-3 py-1.5 text-xs font-bold">
                              {order.status}
                            </span>
                          </td>
                          <td className="p-4">
                            <OrderStatusEditor
                              order={order}
                              onUpdate={updateOrderStatus}
                            />
                          </td>
                        </tr>
                      ))}
                      {orders.length === 0 && (
                        <tr>
                          <td colSpan={6} className="p-10 text-center text-[#858b96]">
                            No customer orders found.
                          </td>
                        </tr>
                      )}
                    </tbody>
                  </table>
                </div>
              </section>
            )}
          </>
        )}
      </main>
    </div>
  )
}

function OrderStatusEditor({
  order,
  onUpdate,
}: {
  order: Order
  onUpdate: (orderId: number, status: string) => Promise<void>
}) {
  const [status, setStatus] = useState(order.status)

  useEffect(() => {
    setStatus(order.status)
  }, [order.status])

  return (
    <form
      className="flex items-center gap-2"
      onSubmit={(event) => {
        event.preventDefault()
        void onUpdate(order.orderId, status)
      }}
    >
      <input
        value={status}
        onChange={(event) => setStatus(event.target.value)}
        aria-label={`Status for order ${order.orderId}`}
        className="w-32 rounded-lg border border-[#e8e5de] px-2 py-2 text-xs outline-none focus:border-[#e87942]"
      />
      <button
        type="submit"
        className="rounded-lg bg-[#172033] p-2 text-white hover:bg-[#e87942]"
        title="Update order status"
      >
        <Save size={15} />
      </button>
    </form>
  )
}
