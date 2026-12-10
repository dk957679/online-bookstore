import { useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import { addCartItem } from '../services/cartOrderService'
import { getBooks, getCategories, type Book, type Category } from '../services/bookService'
import {
  ArrowRight,
  BookOpen,
  Headphones,
  Heart,
  Menu,
  Search,
  ShieldCheck,
  ShoppingBag,
  Sparkles,
  Truck,
  UserRound,
  X,
} from 'lucide-react'
function HomePage() {
  const [search, setSearch] = useState('')
  const [activeCategory, setActiveCategory] = useState('All Books')
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false)
  const [cartCount] = useState(0)
  const [wishlist, setWishlist] = useState<number[]>([])

  const [books, setBooks] = useState<Book[]>([])
  const [categories, setCategories] = useState<Category[]>([])
  const [loading, setLoading] = useState(true)
  const [apiError, setApiError] = useState('')
  const [currentPage, setCurrentPage] = useState(0)
  const [sortBy, setSortBy] = useState('title')
  const pageSize = 8

  useEffect(() => {
    async function loadStoreData() {
      try {
        setLoading(true)
        setApiError('')
        const [bookData, categoryData] = await Promise.all([
          getBooks(),
          getCategories(),
        ])
        setBooks(bookData)
        setCategories(categoryData)
      } catch (error) {
        console.error('Unable to load bookstore data:', error)
        setApiError(
          'Unable to load books. Please check that the backend is running and the API is accessible.',
        )
      } finally {
        setLoading(false)
      }
    }

    loadStoreData()
  }, [])

  const filteredBooks = useMemo(() => {
    const searchText = search.toLowerCase().trim()

    return books.filter((book) => {
      const categoryName = book.category?.name ?? ''
      const matchesCategory =
        activeCategory === 'All Books' || categoryName === activeCategory
      const matchesSearch =
        book.title.toLowerCase().includes(searchText) ||
        book.author.toLowerCase().includes(searchText) ||
        categoryName.toLowerCase().includes(searchText)

      return matchesCategory && matchesSearch
    })
  }, [books, search, activeCategory])

  const sortedBooks = useMemo(() => {
    return [...filteredBooks].sort((a, b) => {
      if (sortBy === 'price-low') return Number(a.price) - Number(b.price)
      if (sortBy === 'price-high') return Number(b.price) - Number(a.price)
      return a.title.localeCompare(b.title)
    })
  }, [filteredBooks, sortBy])

  const totalPages = Math.ceil(sortedBooks.length / pageSize)
  const visibleBooks = sortedBooks.slice(
    currentPage * pageSize,
    (currentPage + 1) * pageSize,
  )

  useEffect(() => {
    setCurrentPage(0)
  }, [search, activeCategory, sortBy])

  const toggleWishlist = (id: number) => {
    setWishlist((current) =>
      current.includes(id)
        ? current.filter((item) => item !== id)
        : [...current, id],
    )
  }
  return (
    <div className="min-h-screen bg-[#faf9f6] text-[#172033]">
      {/* Announcement bar */}
      <div className="bg-[#172033] px-4 py-2.5 text-center text-xs font-medium tracking-wide text-white sm:text-sm">
        <Sparkles className="mr-2 inline-block h-4 w-4 text-[#f3a66b]" />
        A little reading goes a long way. Free delivery on orders above ₹499.
      </div>

      {/* Header */}
      <header className="sticky top-0 z-40 border-b border-[#ece9e2] bg-[#faf9f6]/95 backdrop-blur">
        <div className="mx-auto flex max-w-7xl items-center justify-between px-5 py-4 lg:px-8">
          <a href="#" className="flex items-center gap-2.5">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-[#e87942] text-white">
              <BookOpen size={23} />
            </div>
            <div>
              <div className="text-xl font-extrabold tracking-tight">
                Book<span className="text-[#e87942]">Nest.</span>
              </div>
              <div className="text-[9px] font-semibold uppercase tracking-[0.2em] text-[#858585]">
                Stories live here
              </div>
            </div>
          </a>

          <nav className="hidden items-center gap-8 text-sm font-semibold text-[#626978] md:flex">
            <a href="#" className="text-[#e87942]">Home</a>
            <a href="#books" className="transition hover:text-[#e87942]">Explore Books</a>
            <a href="#categories" className="transition hover:text-[#e87942]">Categories</a>
            <a href="#about" className="transition hover:text-[#e87942]">About Us</a>
          </nav>
<div className="hidden items-center gap-3 md:flex">
  <Link
    to="/cart"
    aria-label="Shopping cart"
    title="Open shopping cart"
    className="relative rounded-full p-2.5 transition hover:bg-[#f0ece5]"
  >
    <ShoppingBag size={20} />
    {cartCount > 0 && (
      <span className="absolute -right-1 -top-1 flex h-5 min-w-5 items-center justify-center rounded-full bg-[#e87942] px-1 text-[10px] font-bold text-white">
        {cartCount}
      </span>
    )}
  </Link>

  <Link
    to="/login"
    className="flex items-center gap-2 rounded-full border border-[#dedbd3] px-5 py-2.5 text-sm font-bold transition hover:border-[#e87942] hover:text-[#e87942]"
  >
    <UserRound size={16} />
    Sign in
  </Link>
</div>


          <button
            className="rounded-lg p-2 md:hidden"
            aria-label="Toggle menu"
            onClick={() => setMobileMenuOpen(!mobileMenuOpen)}
          >
            {mobileMenuOpen ? <X /> : <Menu />}
          </button>
        </div>

        {mobileMenuOpen && (
          <div className="border-t border-[#ece9e2] bg-white px-6 py-5 md:hidden">
            <nav className="flex flex-col gap-4 text-sm font-semibold">
              <a href="#" onClick={() => setMobileMenuOpen(false)}>Home</a>
              <a href="#books" onClick={() => setMobileMenuOpen(false)}>Explore Books</a>
              <a href="#categories" onClick={() => setMobileMenuOpen(false)}>Categories</a>
              <a href="#about" onClick={() => setMobileMenuOpen(false)}>About Us</a>
              <a href="/login" className="text-[#e87942]">Sign in</a>
            </nav>
          </div>
        )}
      </header>

      <main>
        {/* Hero */}
        <section className="relative overflow-hidden">
          <div className="mx-auto grid max-w-7xl items-center gap-10 px-5 py-16 sm:py-20 lg:grid-cols-[1.05fr_0.95fr] lg:px-8 lg:py-24">
            <div className="relative z-10">
              <div className="mb-6 inline-flex items-center gap-2 rounded-full border border-[#f0d7c4] bg-[#fff4eb] px-4 py-2 text-xs font-bold uppercase tracking-wider text-[#b85c2e]">
                <Sparkles size={14} />
                Your next chapter starts here
              </div>

              <h1 className="max-w-2xl text-5xl font-black leading-[1.08] tracking-tight sm:text-6xl lg:text-7xl">
                Find your next
                <span className="block font-serif font-medium italic text-[#e87942]">
                  great read.
                </span>
              </h1>

              <p className="mt-6 max-w-lg text-base leading-8 text-[#687080] sm:text-lg">
                Discover stories, ideas and knowledge worth keeping.
                Explore a handpicked collection of books for every curious mind.
              </p>

              <div className="mt-9 flex max-w-xl items-center rounded-2xl border border-[#e9e4da] bg-white p-2 shadow-[0_12px_35px_rgba(23,32,51,0.07)]">
                <Search className="ml-3 shrink-0 text-[#9298a3]" size={21} />
                <input
                  value={search}
                  onChange={(event) => {
                    setSearch(event.target.value)
                    document.getElementById('books')?.scrollIntoView({ behavior: 'smooth' })
                  }}
                  onKeyDown={(event) => {
                    if (event.key === 'Enter') {
                      document.getElementById('books')?.scrollIntoView({ behavior: 'smooth' })
                    }
                  }}
                  placeholder="Search by title, author or category..."
                  className="w-full min-w-0 bg-transparent px-3 py-3 text-sm outline-none placeholder:text-[#a0a4ad]"
                />
                <button
                  onClick={() => document.getElementById('books')?.scrollIntoView({ behavior: 'smooth' })}
                  className="shrink-0 rounded-xl bg-[#e87942] px-5 py-3 text-sm font-bold text-white transition hover:bg-[#cc6635]"
                >
                  Search
                </button>
              </div>

              <div className="mt-7 flex flex-wrap items-center gap-5 text-xs font-medium text-[#777f8c]">
                <span className="flex items-center gap-2"><ShieldCheck size={16} className="text-[#e87942]" /> Trusted collection</span>
                <span className="flex items-center gap-2"><Truck size={16} className="text-[#e87942]" /> Easy delivery</span>
              </div>
            </div>

            {/* Decorative book display */}
            <div className="relative mx-auto flex h-[370px] w-full max-w-lg items-center justify-center sm:h-[450px]">
              <div className="absolute h-72 w-72 rounded-full bg-[#f4e5d6] blur-2xl sm:h-96 sm:w-96" />
              <div className="absolute right-8 top-7 h-16 w-16 rounded-2xl border border-[#ead5c2] bg-white/70" />
              <div className="absolute bottom-9 left-8 h-10 w-10 rounded-full bg-[#e87942]/20" />

              <div className="relative flex items-end gap-2 sm:gap-4">
                <div className="flex h-56 w-32 -rotate-12 flex-col justify-between rounded-r-lg bg-[#254d45] p-4 text-[#f5e8cc] shadow-2xl sm:h-64 sm:w-40">
                  <span className="text-[9px] tracking-[0.2em]">THE ART OF</span>
                  <span className="font-serif text-2xl font-bold leading-tight sm:text-3xl">Slow<br />Living</span>
                  <span className="text-[9px]">A QUIETER WAY</span>
                </div>
                <div className="z-10 flex h-72 w-36 flex-col justify-between rounded-r-lg bg-[#e87942] p-4 text-white shadow-2xl sm:h-80 sm:w-44">
                  <span className="text-[9px] font-bold tracking-[0.2em]">BOOKNEST EDITION</span>
                  <div>
                    <div className="mb-3 h-1 w-10 bg-white/60" />
                    <span className="font-serif text-3xl font-bold leading-tight sm:text-4xl">Stories<br />That Stay</span>
                  </div>
                  <span className="text-[9px] tracking-wider">OPEN A NEW WORLD</span>
                </div>
                <div className="flex h-52 w-28 rotate-12 flex-col justify-between rounded-r-lg bg-[#d5b978] p-3 text-[#493d2a] shadow-2xl sm:h-60 sm:w-36">
                  <span className="text-[9px] tracking-widest">DISCOVER</span>
                  <span className="font-serif text-2xl font-bold leading-tight">Ideas &<br />Dreams</span>
                  <span className="text-[9px]">VOL. 01</span>
                </div>
              </div>
            </div>
          </div>
        </section>

        {/* Benefits */}
        <section className="border-y border-[#ece9e2] bg-white">
          <div className="mx-auto grid max-w-7xl grid-cols-1 gap-6 px-5 py-6 sm:grid-cols-3 lg:px-8">
            <div className="flex items-center justify-center gap-3">
              <Truck className="text-[#e87942]" size={22} />
              <div><p className="text-sm font-bold">Free delivery</p><p className="text-xs text-[#8b9099]">On orders above ₹499</p></div>
            </div>
            <div className="flex items-center justify-center gap-3">
              <ShieldCheck className="text-[#e87942]" size={22} />
              <div><p className="text-sm font-bold">Secure shopping</p><p className="text-xs text-[#8b9099]">A safe shopping experience</p></div>
            </div>
            <div className="flex items-center justify-center gap-3">
              <Headphones className="text-[#e87942]" size={22} />
              <div><p className="text-sm font-bold">Here to help</p><p className="text-xs text-[#8b9099]">Friendly customer support</p></div>
            </div>
          </div>
        </section>

        {/* Categories */}
        <section id="categories" className="mx-auto max-w-7xl px-5 py-16 lg:px-8">
          <div className="mb-8 flex items-end justify-between gap-4">
            <div>
              <p className="text-xs font-bold uppercase tracking-[0.2em] text-[#e87942]">Explore your interests</p>
              <h2 className="mt-2 text-3xl font-extrabold tracking-tight sm:text-4xl">Browse by category</h2>
            </div>
            <a href="#books" className="hidden items-center gap-2 text-sm font-bold text-[#e87942] sm:flex">
              All books <ArrowRight size={17} />
            </a>
          </div>

          <div className="grid grid-cols-2 gap-3 sm:grid-cols-3 lg:grid-cols-5">
            {categories.map((category, index) => (
              <button
                key={category.id}
                onClick={() => {
                  setActiveCategory(category.name)
                  document.getElementById('books')?.scrollIntoView({ behavior: 'smooth' })
                }}
                className="rounded-2xl bg-[#e2eaf4] p-5 text-left transition hover:-translate-y-1 hover:shadow-lg"
              >
                <span className="text-3xl">{['💻', '📖', '📈', '🌱', '✨'][index % 5]}</span>
                <p className="mt-5 font-bold">{category.name}</p>
                <p className="mt-1 text-xs text-[#727986]">Explore this collection</p>
              </button>
            ))}
            {categories.length === 0 && !loading && !apiError && (
              <p className="col-span-full py-6 text-sm text-[#858b96]">No categories are available yet.</p>
            )}
          </div>
        </section>

        {/* Books */}
        <section id="books" className="bg-white py-16">
          <div className="mx-auto max-w-7xl px-5 lg:px-8">
            <div className="mb-8 flex flex-wrap items-end justify-between gap-4">
              <div>
                <p className="text-xs font-bold uppercase tracking-[0.2em] text-[#e87942]">A few good choices</p>
                <h2 className="mt-2 text-3xl font-extrabold tracking-tight sm:text-4xl">Books worth opening</h2>
                <p className="mt-2 text-sm text-[#858b96]">Discover something you'll love reading.</p>
              </div>

              <select
                value={sortBy}
                onChange={(event) => setSortBy(event.target.value)}
                className="rounded-xl border border-[#e8e5de] bg-white px-4 py-3 text-sm outline-none focus:border-[#e87942]"
                aria-label="Sort books"
              >
                <option value="title">Sort by title</option>
                <option value="price-low">Price: Low to High</option>
                <option value="price-high">Price: High to Low</option>
              </select>
            </div>

            <div className="mb-8 flex gap-2 overflow-x-auto pb-2">
              {['All Books', ...categories.map((category) => category.name)].map((category) => (
                <button
                  key={category}
                  onClick={() => setActiveCategory(category)}
                  className={`shrink-0 rounded-full px-5 py-2.5 text-xs font-bold transition ${
                    activeCategory === category
                      ? 'bg-[#172033] text-white'
                      : 'border border-[#e8e5de] bg-white text-[#687080] hover:border-[#e87942] hover:text-[#e87942]'
                  }`}
                >
                  {category}
                </button>
              ))}
            </div>

            {loading ? (
              <div className="py-16 text-center text-[#858b96]">
                Loading books from our bookstore...
              </div>
            ) : apiError ? (
              <div className="rounded-2xl bg-red-50 p-8 text-center text-sm text-red-600">
                {apiError}
                <p className="mt-2 text-xs">Confirm that Spring Boot is running on port 8080, then refresh this page.</p>
              </div>
            ) : filteredBooks.length === 0 ? (
              <div className="rounded-2xl bg-[#faf9f6] py-16 text-center">
                <BookOpen className="mx-auto text-[#b0a99e]" size={35} />
                <p className="mt-4 font-bold">No books found</p>
                <p className="mt-1 text-sm text-[#858b96]">Try another search or category.</p>
                <button
                  onClick={() => {
                    setSearch('')
                    setActiveCategory('All Books')
                  }}
                  className="mt-4 font-bold text-[#e87942]"
                >
                  Clear filters
                </button>
              </div>
            ) : (
              <>
                <div className="grid grid-cols-1 gap-5 sm:grid-cols-2 lg:grid-cols-4">
                  {visibleBooks.map((book, index) => (
                    <article
                      key={book.id}
                      className="group overflow-hidden rounded-2xl border border-[#eeece6] bg-white transition duration-300 hover:-translate-y-1 hover:shadow-lg"
                    >
                      <div className="relative flex h-64 items-center justify-center bg-[#f6f4ef] p-6">
                        <span className="absolute left-4 top-4 rounded-full bg-white px-3 py-1.5 text-[9px] font-extrabold tracking-wider text-[#b85c2e] shadow-sm">
                          BOOKNEST PICK
                        </span>
                        <button
                          onClick={() => toggleWishlist(book.id)}
                          aria-label="Toggle wishlist"
                          className="absolute right-4 top-4 rounded-full bg-white p-2.5 shadow-sm transition hover:text-[#e87942]"
                        >
                          <Heart
                            size={17}
                            fill={wishlist.includes(book.id) ? '#e87942' : 'none'}
                            color={wishlist.includes(book.id) ? '#e87942' : 'currentColor'}
                          />
                        </button>
                        <div
                          className={`relative flex h-48 w-32 flex-col justify-between rounded-r-md p-4 shadow-xl transition group-hover:-rotate-2 group-hover:scale-105 ${
                            [
                              'bg-[#dce8dc] text-[#254d39]',
                              'bg-[#e8d7bd] text-[#63452b]',
                              'bg-[#d7e1ed] text-[#213b59]',
                              'bg-[#ead9a9] text-[#6d4c1f]',
                            ][index % 4]
                          }`}
                        >
                          <span className="text-[8px] font-bold tracking-widest">BOOKNEST EDITION</span>
                          <span className="font-serif text-2xl font-bold leading-tight">{book.title}</span>
                          <span className="text-[9px] font-semibold">{book.author}</span>
                        </div>
                      </div>

                      <div className="p-5">
                        <div className="flex items-center justify-between gap-2">
                          <span className="text-[10px] font-bold uppercase tracking-wider text-[#e87942]">
                            {book.category?.name ?? 'General'}
                          </span>
                          <span className="text-xs text-[#858b96]">
                            {book.stockQuantity > 0 ? 'In stock' : 'Out of stock'}
                          </span>
                        </div>
                        <Link
                           to={`/books/${book.id}`}
                           className="mt-2 block text-lg font-extrabold hover:text-[#e87942]"
                        >
                           {book.title}
                        </Link>
                        <p className="mt-1 text-xs text-[#858b96]">by {book.author}</p>
                        <div className="mt-5 flex items-center justify-between gap-2">
                          <span className="text-lg font-extrabold">₹{Number(book.price).toFixed(2)}</span>
                          <button
                            disabled={book.stockQuantity <= 0}
                            onClick={async () => {
                               try {
                                      await addCartItem(book.id, 1)
                                      alert(`${book.title} added to your cart!`)
                                   } catch (error: any) {
                                      alert(error.response?.data?.message || 'Please login as a customer to add books to your cart.')
                                      }
                                  }
                                }
                            className="flex items-center gap-2 rounded-xl bg-[#172033] px-3 py-2.5 text-xs font-bold text-white transition hover:bg-[#e87942] disabled:cursor-not-allowed disabled:bg-gray-400"
                          >
                            <ShoppingBag size={15} />
                            {book.stockQuantity > 0 ? 'Add' : 'Unavailable'}
                          </button>
                        </div>
                      </div>
                    </article>
                  ))}
                </div>

                {totalPages > 1 && (
                  <div className="mt-10 flex items-center justify-center gap-4">
                    <button
                      disabled={currentPage === 0}
                      onClick={() => setCurrentPage((page) => page - 1)}
                      className="rounded-xl border border-[#dedbd3] px-4 py-2 text-sm font-bold disabled:opacity-40"
                    >
                      Previous
                    </button>
                    <span className="text-sm font-semibold text-[#687080]">
                      Page {currentPage + 1} of {totalPages}
                    </span>
                    <button
                      disabled={currentPage >= totalPages - 1}
                      onClick={() => setCurrentPage((page) => page + 1)}
                      className="rounded-xl border border-[#dedbd3] px-4 py-2 text-sm font-bold disabled:opacity-40"
                    >
                      Next
                    </button>
                  </div>
                )}
              </>
            )}

            <div className="mt-10 text-center">
              <button
                onClick={() => {
                  setSearch('')
                  setActiveCategory('All Books')
                  setSortBy('title')
                  setCurrentPage(0)
                }}
                className="inline-flex items-center gap-2 rounded-full border border-[#dedbd3] px-7 py-3 text-sm font-bold transition hover:border-[#e87942] hover:text-[#e87942]"
              >
                Explore all books <ArrowRight size={17} />
              </button>
            </div>
          </div>
        </section>

        {/* About / CTA */}
        <section id="about" className="mx-auto max-w-7xl px-5 py-16 lg:px-8">
          <div className="relative overflow-hidden rounded-[2rem] bg-[#172033] px-7 py-12 text-white sm:px-12 sm:py-16">
            <div className="absolute -right-16 -top-24 h-72 w-72 rounded-full bg-[#e87942]/20 blur-3xl" />
            <div className="relative max-w-2xl">
              <span className="text-xs font-bold uppercase tracking-[0.2em] text-[#f3a66b]">More than just books</span>
              <h2 className="mt-4 font-serif text-4xl font-bold leading-tight sm:text-5xl">
                Every book opens a door to somewhere new.
              </h2>
              <p className="mt-5 max-w-xl leading-7 text-white/65">
                From your first line of code to your next big idea,
                find books that inspire you to keep learning and growing.
              </p>
              <a href="#books" className="mt-8 inline-flex items-center gap-2 rounded-xl bg-[#e87942] px-6 py-3.5 text-sm font-bold text-white transition hover:bg-[#cc6635]">
                Find your next read <ArrowRight size={17} />
              </a>
            </div>
          </div>
        </section>
      </main>

      {/* Footer */}
      <footer className="border-t border-[#ece9e2] bg-white">
        <div className="mx-auto flex max-w-7xl flex-col justify-between gap-5 px-5 py-8 sm:flex-row sm:items-center lg:px-8">
          <div className="flex items-center gap-2">
            <BookOpen className="text-[#e87942]" size={21} />
            <span className="font-extrabold">BookNest.</span>
          </div>
          <p className="text-xs text-[#858b96]">© 2026 BookNest. Made for readers, by readers.</p>
          <div className="flex gap-5 text-xs font-semibold text-[#687080]">
            <a href="#about" className="hover:text-[#e87942]">About</a>
            <a href="/login" className="hover:text-[#e87942]">Account</a>
            <a href="#books" className="hover:text-[#e87942]">Books</a>
          </div>
        </div>
      </footer>
    </div>
  )
}

export default HomePage
