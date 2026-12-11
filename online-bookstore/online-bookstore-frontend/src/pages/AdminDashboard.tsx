
import { Link, useNavigate } from 'react-router-dom'
import {
  BookOpen,
  ShoppingBag,
  BarChart3,
  LogOut,
  ArrowRight,
  Tags,
  Warehouse,
  Bell,
  Store,
} from 'lucide-react'
import type { LucideIcon } from 'lucide-react'
import { useAuth } from '../context/AuthContext'

type AdminModule = {
  title: string
  description: string
  icon: LucideIcon
  path: string
}

const modules: AdminModule[] = [
  {
    title: 'Manage Books',
    description: 'Add, update and remove books',
    icon: BookOpen,
    path: '/admin/management',
  },
  {
    title: 'Categories',
    description: 'Create and organize bookstore categories',
    icon: Tags,
    path: '/admin/management',
  },
  {
    title: 'Orders',
    description: 'Review customer orders and update status',
    icon: ShoppingBag,
    path: '/admin/management',
  },
  {
    title: 'Inventory',
    description: 'Monitor stock and low-stock alerts',
    icon: Warehouse,
    path: '/admin/operations',
  },
  {
    title: 'Sales Reports',
    description: 'Review sales and business performance',
    icon: BarChart3,
    path: '/admin/operations',
  },
  {
    title: 'Notifications',
    description: 'View alerts and bookstore updates',
    icon: Bell,
    path: '/notifications',
  },
]

export default function AdminDashboard() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  function handleLogout() {
    logout()
    navigate('/login', { replace: true })
  }

  return (
      <div className="min-h-screen bg-[#f5f6f8]">

        {/* Header */}
        <header className="border-b border-[#e8eaf0] bg-white">
          <div className="mx-auto flex max-w-7xl flex-wrap items-center justify-between gap-3 px-5 py-4">

            <Link
                to="/admin/dashboard"
                className="flex items-center gap-2 text-xl font-extrabold text-[#172033]"
            >
              <BookOpen className="text-[#e87942]" />

              BookNest

              <span className="text-[#e87942]">
              Admin
            </span>
            </Link>

            <div className="flex items-center gap-3">
              <Link
                  to="/notifications"
                  className="flex items-center gap-2 rounded-xl border border-[#e8e5de] px-4 py-2 text-sm font-bold transition hover:border-[#e87942] hover:text-[#e87942]"
              >
                <Bell size={16} />
                Notifications
              </Link>

              <button
                  onClick={handleLogout}
                  className="flex items-center gap-2 rounded-xl border border-[#e8e5de] px-4 py-2 text-sm font-bold transition hover:border-[#e87942] hover:text-[#e87942]"
              >
                <LogOut size={16} />
                Sign out
              </button>
            </div>
          </div>
        </header>

        {/* Dashboard Content */}
        <main className="mx-auto max-w-7xl px-5 py-12">

          <p className="text-xs font-bold uppercase tracking-[0.2em] text-[#e87942]">
            Administration
          </p>

          <h1 className="mt-2 text-3xl font-extrabold text-[#172033]">
            Admin Dashboard
          </h1>

          <p className="mt-2 text-[#858b96]">
            Welcome, {user?.name || 'Admin'}. Manage your bookstore operations here.
          </p>

          {/* Dashboard Modules */}
          <div className="mt-9 grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
            {modules.map((module) => {
              const Icon = module.icon

              return (
                  <Link
                      to={module.path}
                      key={module.title}
                      className="group rounded-2xl border border-[#e8eaf0] bg-white p-6 transition duration-200 hover:-translate-y-1 hover:border-[#e87942] hover:shadow-lg"
                  >
                <span className="inline-flex rounded-xl bg-[#fff0e6] p-3 text-[#e87942]">
                  <Icon size={24} />
                </span>

                    <h2 className="mt-5 font-extrabold text-[#172033]">
                      {module.title}
                    </h2>

                    <p className="mt-1 text-sm text-[#858b96]">
                      {module.description}
                    </p>

                    <span className="mt-5 inline-flex items-center gap-2 text-sm font-bold text-[#e87942]">
                  Open Module

                  <ArrowRight
                      size={15}
                      className="transition group-hover:translate-x-1"
                  />
                </span>
                  </Link>
              )
            })}
          </div>

          {/* Quick Access */}
          <div className="mt-10 rounded-2xl border border-[#e8eaf0] bg-white p-6">

            <h2 className="font-extrabold text-[#172033]">
              Admin Quick Access
            </h2>

            <p className="mt-1 text-sm text-[#858b96]">
              Quickly access the main bookstore management sections.
            </p>

            <div className="mt-5 flex flex-wrap gap-3">

              <Link
                  to="/admin/management"
                  className="rounded-xl bg-[#172033] px-5 py-3 text-sm font-bold text-white transition hover:bg-[#e87942]"
              >
                Manage Store
              </Link>

              <Link
                  to="/admin/operations"
                  className="rounded-xl bg-[#e87942] px-5 py-3 text-sm font-bold text-white transition hover:bg-[#172033]"
              >
                Inventory & Reports
              </Link>

              <Link
                  to="/notifications"
                  className="flex items-center gap-2 rounded-xl border border-[#e8e5de] px-5 py-3 text-sm font-bold transition hover:border-[#e87942] hover:text-[#e87942]"
              >
                <Bell size={16} />
                Notifications
              </Link>

              {/* Opens the customer storefront without logging out the admin. */}
              <Link
                  to="/"
                  className="flex items-center gap-2 rounded-xl border border-[#e8e5de] px-5 py-3 text-sm font-bold transition hover:border-[#e87942] hover:text-[#e87942]"
              >
                <Store size={16} />
                View Customer Store
              </Link>

            </div>
          </div>

        </main>
      </div>
  )
}
