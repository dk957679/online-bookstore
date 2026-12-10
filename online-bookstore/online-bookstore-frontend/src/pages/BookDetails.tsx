
import { useEffect, useState } from 'react'
import { addCartItem } from '../services/cartOrderService'
import { Link, useParams } from 'react-router-dom'
import { ArrowLeft, BookOpen, Star, ShoppingBag } from 'lucide-react'
import api from '../services/api'

type Book = {
  id: number
  title: string
  author: string
  isbn: string
  price: number
  stockQuantity: number
  category?: {
    id: number
    name: string
  } | null
}

type Review = {
  id: number
  rating: number
  comment: string
  userName?: string
  customerName?: string
  createdAt?: string
}

export default function BookDetails() {
  const { bookId } = useParams<{ bookId: string }>()

  const [book, setBook] = useState<Book | null>(null)
  const [reviews, setReviews] = useState<Review[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [addingToCart, setAddingToCart] = useState(false)

  useEffect(() => {
    async function loadBookDetails() {
      try {
        setLoading(true)
        setError('')

        const [bookResponse, reviewResponse] = await Promise.all([
          api.get(`/books/${bookId}`),
          api.get(`/reviews/books/${bookId}`),
        ])

        setBook(bookResponse.data)

        const reviewData = reviewResponse.data
        setReviews(
          Array.isArray(reviewData)
            ? reviewData
            : Array.isArray(reviewData?.content)
              ? reviewData.content
              : [],
        )
      } catch (err) {
        console.error('Unable to load book details:', err)
        setError('Unable to load this book. Please try again.')
      } finally {
        setLoading(false)
      }
    }

    if (bookId) {
      loadBookDetails()
    }
  }, [bookId])

  if (loading) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-[#faf9f6]">
        <p className="text-[#687080]">Loading book details...</p>
      </div>
    )
  }

  if (error || !book) {
    return (
      <div className="flex min-h-screen flex-col items-center justify-center bg-[#faf9f6] px-5">
        <p className="mb-5 text-red-600">{error || 'Book not found.'}</p>
        <Link to="/" className="font-bold text-[#e87942]">
          Back to homepage
        </Link>
      </div>
    )
  }

  const averageRating =
    reviews.length > 0
      ? reviews.reduce((total, review) => total + Number(review.rating || 0), 0) /
        reviews.length
      : 0

  return (
    <div className="min-h-screen bg-[#faf9f6] text-[#172033]">
      <header className="border-b border-[#eeece6] bg-white px-5 py-5">
        <div className="mx-auto flex max-w-6xl items-center justify-between">
          <Link to="/" className="text-2xl font-black tracking-tight">
            Book<span className="text-[#e87942]">Nest</span>
          </Link>

          <Link
            to="/"
            className="flex items-center gap-2 text-sm font-bold text-[#687080] hover:text-[#e87942]"
          >
            <ArrowLeft size={17} />
            Back to books
          </Link>
        </div>
      </header>

      <main className="mx-auto max-w-6xl px-5 py-12">
        <section className="grid gap-10 rounded-3xl bg-white p-6 shadow-sm md:grid-cols-2 md:p-10">
          <div className="flex min-h-80 items-center justify-center rounded-2xl bg-[#f2efe8] p-8">
            <div className="flex h-72 w-48 flex-col justify-between rounded-r-lg bg-[#dce8dc] p-6 text-[#254d39] shadow-2xl">
              <span className="text-xs font-bold tracking-widest">
                BOOKNEST EDITION
              </span>
              <BookOpen size={45} />
              <div>
                <h2 className="font-serif text-3xl font-bold leading-tight">
                  {book.title}
                </h2>
                <p className="mt-3 text-sm font-semibold">{book.author}</p>
              </div>
            </div>
          </div>

          <div className="flex flex-col justify-center">
            <p className="text-xs font-bold uppercase tracking-widest text-[#e87942]">
              {book.category?.name ?? 'General'}
            </p>

            <h1 className="mt-3 text-3xl font-black leading-tight md:text-4xl">
              {book.title}
            </h1>

            <p className="mt-3 text-lg text-[#687080]">
              By {book.author}
            </p>

            <div className="mt-5 flex items-center gap-2">
              <div className="flex text-[#e6a23c]">
                {[1, 2, 3, 4, 5].map((number) => (
                  <Star
                    key={number}
                    size={17}
                    fill={number <= Math.round(averageRating) ? 'currentColor' : 'none'}
                  />
                ))}
              </div>
              <span className="text-sm text-[#687080]">
                {reviews.length > 0
                  ? `${averageRating.toFixed(1)} (${reviews.length} reviews)`
                  : 'No reviews yet'}
              </span>
            </div>

            <p className="mt-7 text-3xl font-black">
              ₹{Number(book.price).toFixed(2)}
            </p>

            <div className="mt-6 space-y-3 border-t border-[#eeece6] pt-6 text-sm">
              <p>
                <span className="font-bold">ISBN:</span> {book.isbn}
              </p>
              <p>
                <span className="font-bold">Category:</span>{' '}
                {book.category?.name ?? 'General'}
              </p>
              <p>
                <span className="font-bold">Availability:</span>{' '}
                <span className={book.stockQuantity > 0 ? 'text-green-700' : 'text-red-600'}>
                  {book.stockQuantity > 0
                    ? `${book.stockQuantity} available`
                    : 'Out of stock'}
                </span>
              </p>
            </div>
<button
  disabled={book.stockQuantity <= 0 || addingToCart}
  onClick={async () => {
    try {
      setAddingToCart(true)

      await addCartItem(book.id, 1)

      alert(`${book.title} added to your cart successfully!`)
    } catch (err: any) {
      if (err.response?.status === 401) {
        alert('Please log in as a customer before adding books to your cart.')
      } else {
        alert(
          err.response?.data?.message ||
          'Unable to add this book to your cart. Please try again.'
        )
      }
    } finally {
      setAddingToCart(false)
    }
  }}
  className="mt-8 flex items-center justify-center gap-3 rounded-xl bg-[#172033] px-6 py-4 font-bold text-white transition hover:bg-[#e87942] disabled:cursor-not-allowed disabled:bg-gray-400"
>
  <ShoppingBag size={19} />
  {addingToCart
    ? 'Adding to Cart...'
    : book.stockQuantity > 0
      ? 'Add to Cart'
      : 'Out of Stock'}
</button>
            <p className="mt-3 text-xs text-[#858b96]">
              Cart integration will be connected in the next step.
            </p>
          </div>
        </section>

        <section className="mt-12">
          <h2 className="text-2xl font-black">Customer Reviews</h2>
          <p className="mt-2 text-sm text-[#858b96]">
            See what readers think about this book.
          </p>

          {reviews.length === 0 ? (
            <div className="mt-6 rounded-2xl bg-white p-10 text-center">
              <Star className="mx-auto text-[#e6a23c]" size={35} />
              <p className="mt-4 font-bold">No reviews yet</p>
              <p className="mt-2 text-sm text-[#858b96]">
                Be the first to share your experience with this book.
              </p>
            </div>
          ) : (
            <div className="mt-6 grid gap-4">
              {reviews.map((review) => (
                <article
                  key={review.id}
                  className="rounded-2xl border border-[#eeece6] bg-white p-6"
                >
                  <div className="flex items-center justify-between gap-3">
                    <p className="font-bold">
                      {review.userName || review.customerName || 'Customer'}
                    </p>
                    <span className="text-xs text-[#858b96]">
                      {review.createdAt
                        ? new Date(review.createdAt).toLocaleDateString()
                        : ''}
                    </span>
                  </div>

                  <div className="mt-3 flex text-[#e6a23c]">
                    {[1, 2, 3, 4, 5].map((number) => (
                      <Star
                        key={number}
                        size={16}
                        fill={number <= Number(review.rating) ? 'currentColor' : 'none'}
                      />
                    ))}
                  </div>

                  <p className="mt-3 text-sm leading-6 text-[#687080]">
                    {review.comment}
                  </p>
                </article>
              ))}
            </div>
          )}
        </section>
      </main>
    </div>
  )
}
