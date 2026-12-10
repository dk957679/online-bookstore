
import { Link } from 'react-router-dom'
import {
  BookOpen,
  ShoppingBag,
  Bell,
  LogOut,
  ArrowRight,
} from 'lucide-react'
import { useAuth } from '../context/AuthContext'

export default function CustomerDashboard() {
  const { user, logout } = useAuth()

  const dashboardItems = [
    {
      title: 'Browse Books',
      description: 'Discover your next read',
      icon: BookOpen,
      link: '/',
      color: 'bg-[#f4e4dc]',
    },
    {
      title: 'My Orders',
      description: 'View your order history',
      icon: ShoppingBag,
      link: '/orders',
      color: 'bg-[#e2eaf4]',
    },
    {
      title: 'My Cart',
      description: 'View and manage your cart',
      icon: ShoppingBag,
      link: '/cart',
      color: 'bg-[#e8e3f5]',
    },
    {
      title: 'Notifications',
      description: 'Stay up to date',
      icon: Bell,
      link: '/notifications',
      color: 'bg-[#e0eee4]',
    },
  ]

  return (
    <div className="min-h-screen bg-[#faf9f6]">
      <header className="border-b border-[#ece9e2] bg-white">
        <div className="mx-auto flex max-w-7xl items-center justify-between px-5 py-4">
          <Link to="/" className="flex items-center gap-2 text-xl font-extrabold">
            <BookOpen className="text-[#e87942]" />
            BookNest<span className="text-[#e87942]">.</span>
          </Link>

          <button
            onClick={logout}
            className="flex items-center gap-2 rounded-xl border border-[#e8e5de] px-4 py-2 text-sm font-bold hover:text-[#e87942]"
          >
            <LogOut size={16} />
            Sign out
          </button>
        </div>
      </header>

      <main className="mx-auto max-w-7xl px-5 py-12">
        <p className="text-xs font-bold uppercase tracking-[0.2em] text-[#e87942]">
          Customer account
        </p>

        <h1 className="mt-2 text-3xl font-extrabold sm:text-4xl">
          Welcome, {user?.name}!
        </h1>

        <p className="mt-2 text-[#858b96]">
          Manage your bookstore activity from one place.
        </p>

        <div className="mt-9 grid gap-5 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
          {dashboardItems.map((item) => {
            const Icon = item.icon

            return (
              <Link
                key={item.title}
                to={item.link}
                className="rounded-2xl border border-[#eeece6] bg-white p-6 transition hover:-translate-y-1 hover:shadow-lg"
              >
                <span className={`inline-flex rounded-xl p-3 ${item.color}`}>
                  <Icon size={23} />
                </span>

                <h2 className="mt-5 font-extrabold">
                  {item.title}
                </h2>

                <p className="mt-1 text-sm text-[#858b96]">
                  {item.description}
                </p>

                <span className="mt-5 inline-flex items-center gap-2 text-sm font-bold text-[#e87942]">
                  Open <ArrowRight size={15} />
                </span>
              </Link>
            )
          })}
        </div>

        <div className="mt-8 rounded-2xl bg-[#172033] p-8 text-white">
          <h2 className="text-2xl font-bold">
            Ready for another chapter?
          </h2>

          <p className="mt-2 text-sm text-white/65">
            Explore the collection and find a book that inspires you.
          </p>

          <Link
            to="/"
            className="mt-6 inline-flex items-center gap-2 rounded-xl bg-[#e87942] px-5 py-3 text-sm font-bold"
          >
            Explore books <ArrowRight size={16} />
          </Link>
        </div>
      </main>
    </div>
  )
}
