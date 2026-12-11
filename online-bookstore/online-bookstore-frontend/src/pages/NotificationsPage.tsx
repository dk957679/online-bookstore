
import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import {
  Bell,
  CheckCheck,
  Check,
  ShoppingBag,
  CreditCard,
  AlertTriangle,
  Package,
  RefreshCw,
  ChevronLeft,
  ChevronRight,
  Inbox,
  Home,
} from 'lucide-react'
import api from '../services/api'
import { useAuth } from '../context/AuthContext'

type Notification = {
  id: number
  type: string
  title: string
  message: string
  referenceType?: string
  referenceId?: number
  read: boolean
  createdAt: string
}

type PageResponse<T> = {
  content: T[]
  totalPages: number
  totalElements: number
  number: number
  size: number
}

type Tab = 'ALL' | 'UNREAD'

const PAGE_SIZE = 10

function getNotificationIcon(type: string) {
  switch (type) {
    case 'ORDER_PLACED':
      return <ShoppingBag size={20} />
    case 'PAYMENT_SUCCESS':
      return <CreditCard size={20} />
    case 'PAYMENT_FAILED':
      return <AlertTriangle size={20} />
    case 'LOW_STOCK':
      return <Package size={20} />
    default:
      return <Bell size={20} />
  }
}

function formatDate(value: string) {
  if (!value) return 'Date unavailable'

  const date = new Date(value)

  if (Number.isNaN(date.getTime())) {
    return 'Date unavailable'
  }

  return date.toLocaleString('en-IN', {
    dateStyle: 'medium',
    timeStyle: 'short',
  })
}

function getErrorMessage(error: unknown, fallback: string) {
  const err = error as {
    response?: {
      data?: {
        message?: string
        error?: string
      }
    }
  }

  return err?.response?.data?.message ||
      err?.response?.data?.error ||
      fallback
}

function getUnreadCount(data: unknown): number {
  if (typeof data === 'number') {
    return Math.max(0, data)
  }

  if (typeof data === 'string') {
    const parsed = Number(data)
    return Number.isFinite(parsed) ? Math.max(0, parsed) : 0
  }

  if (data && typeof data === 'object') {
    const response = data as {
      count?: number
      unreadCount?: number
    }

    const count = response.count ?? response.unreadCount

    return typeof count === 'number' ? Math.max(0, count) : 0
  }

  return 0
}

export default function NotificationsPage() {
  const { user } = useAuth()

  // Send users back to the dashboard matching their logged-in role.
  const homePath =
      user?.role === 'ADMIN'
          ? '/admin/dashboard'
          : '/customer/dashboard'

  const [notifications, setNotifications] = useState<Notification[]>([])
  const [tab, setTab] = useState<Tab>('ALL')
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [totalElements, setTotalElements] = useState(0)
  const [unreadCount, setUnreadCount] = useState(0)

  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const [actionLoading, setActionLoading] = useState<number | null>(null)
  const [markingAll, setMarkingAll] = useState(false)

  const loadNotifications = useCallback(async () => {
    try {
      setLoading(true)
      setError('')

      const endpoint =
          tab === 'UNREAD'
              ? '/notifications/unread'
              : '/notifications'

      const [listResponse, countResponse] = await Promise.all([
        api.get(endpoint, {
          params: {
            page,
            size: PAGE_SIZE,
          },
        }),
        api.get('/notifications/unread/count'),
      ])

      const data = listResponse.data as PageResponse<Notification>

      const content = Array.isArray(data?.content)
          ? data.content
          : []

      setNotifications(content)
      setTotalPages(data?.totalPages ?? 0)
      setTotalElements(data?.totalElements ?? content.length)
      setUnreadCount(getUnreadCount(countResponse.data))
    } catch (err: unknown) {
      setNotifications([])
      setTotalPages(0)
      setTotalElements(0)

      setError(
          getErrorMessage(
              err,
              'Unable to load notifications. Please try again.'
          )
      )
    } finally {
      setLoading(false)
    }
  }, [tab, page])

  useEffect(() => {
    loadNotifications()
  }, [loadNotifications])

  const markAsRead = async (id: number) => {
    try {
      setActionLoading(id)

      await api.patch(`/notifications/${id}/read`)

      await loadNotifications()
    } catch (err: unknown) {
      alert(
          getErrorMessage(
              err,
              'Unable to mark notification as read.'
          )
      )
    } finally {
      setActionLoading(null)
    }
  }

  const markAllAsRead = async () => {
    try {
      setMarkingAll(true)

      await api.patch('/notifications/read-all')

      await loadNotifications()
    } catch (err: unknown) {
      alert(
          getErrorMessage(
              err,
              'Unable to mark all notifications as read.'
          )
      )
    } finally {
      setMarkingAll(false)
    }
  }

  const changeTab = (nextTab: Tab) => {
    if (tab !== nextTab) {
      setTab(nextTab)
      setPage(0)
    }
  }

  const goToPreviousPage = () => {
    setPage((current) => Math.max(0, current - 1))
  }

  const goToNextPage = () => {
    setPage((current) => Math.min(totalPages - 1, current + 1))
  }

  return (
      <div className="min-h-screen bg-[#faf9f6] px-4 py-8 sm:px-8">
        <div className="mx-auto max-w-5xl">

          {/* Page Header */}
          <div className="mb-8 flex flex-wrap items-center justify-between gap-4">
            <div>
              <div className="mb-2 flex items-center gap-3">
                <div className="rounded-xl bg-[#172033] p-3 text-white">
                  <Bell size={24} />
                </div>

                <h1 className="text-3xl font-bold text-[#172033]">
                  Notifications
                </h1>
              </div>

              <p className="text-sm text-gray-500">
                Stay updated with your bookstore activities.
              </p>
            </div>

            <div className="flex flex-wrap items-center gap-3">
              <Link
                  to={homePath}
                  className="flex items-center gap-2 rounded-xl border border-gray-200 bg-white px-4 py-3 text-sm font-semibold text-[#172033] transition hover:border-[#e87942] hover:text-[#e87942]"
              >
                <Home size={17} />
                Home
              </Link>

              <div className="rounded-xl border border-orange-100 bg-white px-5 py-3 shadow-sm">
                <p className="text-xs font-medium text-gray-500">
                  Unread notifications
                </p>

                <p className="text-2xl font-bold text-[#e87942]">
                  {unreadCount}
                </p>
              </div>
            </div>
          </div>

          {/* Tabs and Actions */}
          <div className="mb-5 flex flex-wrap items-center justify-between gap-3">
            <div className="flex gap-2">
              <button
                  onClick={() => changeTab('ALL')}
                  className={`rounded-lg px-5 py-2.5 text-sm font-semibold transition ${
                      tab === 'ALL'
                          ? 'bg-[#172033] text-white'
                          : 'border border-gray-200 bg-white text-gray-600 hover:bg-gray-50'
                  }`}
              >
                All Notifications
              </button>

              <button
                  onClick={() => changeTab('UNREAD')}
                  className={`rounded-lg px-5 py-2.5 text-sm font-semibold transition ${
                      tab === 'UNREAD'
                          ? 'bg-[#172033] text-white'
                          : 'border border-gray-200 bg-white text-gray-600 hover:bg-gray-50'
                  }`}
              >
                Unread ({unreadCount})
              </button>
            </div>

            <div className="flex gap-2">
              <button
                  onClick={loadNotifications}
                  disabled={loading}
                  className="flex items-center gap-2 rounded-lg border border-gray-200 bg-white px-4 py-2.5 text-sm font-medium text-gray-600 hover:bg-gray-50 disabled:opacity-50"
              >
                <RefreshCw
                    size={16}
                    className={loading ? 'animate-spin' : ''}
                />
                Refresh
              </button>

              {unreadCount > 0 && (
                  <button
                      onClick={markAllAsRead}
                      disabled={markingAll || loading}
                      className="flex items-center gap-2 rounded-lg bg-[#e87942] px-4 py-2.5 text-sm font-semibold text-white transition hover:bg-[#d56835] disabled:opacity-50"
                  >
                    <CheckCheck size={16} />
                    {markingAll ? 'Please wait...' : 'Mark all read'}
                  </button>
              )}
            </div>
          </div>

          {/* Notifications List */}
          <div className="overflow-hidden rounded-2xl border border-gray-100 bg-white shadow-sm">
            {loading ? (
                <div className="p-16 text-center text-gray-500">
                  <RefreshCw
                      className="mx-auto mb-3 animate-spin"
                      size={28}
                  />
                  Loading notifications...
                </div>
            ) : error ? (
                <div className="p-12 text-center">
                  <p className="mb-4 text-red-600">{error}</p>

                  <button
                      onClick={loadNotifications}
                      className="rounded-lg bg-[#172033] px-5 py-2 text-white transition hover:bg-[#e87942]"
                  >
                    Try again
                  </button>
                </div>
            ) : notifications.length === 0 ? (
                <div className="p-16 text-center">
                  <Inbox
                      className="mx-auto mb-4 text-gray-300"
                      size={48}
                  />

                  <h2 className="text-lg font-semibold text-[#172033]">
                    No notifications found
                  </h2>

                  <p className="mt-2 text-sm text-gray-500">
                    {tab === 'UNREAD'
                        ? "You're all caught up!"
                        : 'Your notifications will appear here.'}
                  </p>
                </div>
            ) : (
                <div className="divide-y divide-gray-100">
                  {notifications.map((notification) => (
                      <div
                          key={notification.id}
                          className={`flex gap-4 p-5 transition hover:bg-gray-50 ${
                              !notification.read ? 'bg-orange-50/40' : ''
                          }`}
                      >
                        {/* Notification Icon */}
                        <div
                            className={`mt-1 flex h-11 w-11 shrink-0 items-center justify-center rounded-xl ${
                                notification.read
                                    ? 'bg-gray-100 text-gray-500'
                                    : 'bg-orange-100 text-[#e87942]'
                            }`}
                        >
                          {getNotificationIcon(notification.type)}
                        </div>

                        {/* Notification Details */}
                        <div className="min-w-0 flex-1">
                          <div className="flex flex-wrap items-center gap-2">
                            <h3 className="font-semibold text-[#172033]">
                              {notification.title}
                            </h3>

                            {!notification.read && (
                                <span className="rounded-full bg-orange-100 px-2 py-0.5 text-xs font-semibold text-[#c65e2d]">
                          New
                        </span>
                            )}
                          </div>

                          <p className="mt-1 text-sm leading-6 text-gray-600">
                            {notification.message}
                          </p>

                          <p className="mt-2 text-xs text-gray-400">
                            {formatDate(notification.createdAt)}
                          </p>
                        </div>

                        {/* Mark as Read */}
                        {!notification.read && (
                            <button
                                onClick={() => markAsRead(notification.id)}
                                disabled={
                                    actionLoading === notification.id ||
                                    markingAll
                                }
                                title="Mark as read"
                                className="flex h-9 shrink-0 items-center gap-2 self-center rounded-lg border border-gray-200 px-3 text-xs font-semibold text-gray-600 transition hover:border-orange-200 hover:bg-orange-50 hover:text-[#e87942] disabled:opacity-50"
                            >
                              <Check size={15} />

                              <span className="hidden sm:inline">
                        {actionLoading === notification.id
                            ? 'Saving...'
                            : 'Mark read'}
                      </span>
                            </button>
                        )}
                      </div>
                  ))}
                </div>
            )}
          </div>

          {/* Pagination */}
          {!loading && !error && totalElements > 0 && (
              <div className="mt-5 flex flex-wrap items-center justify-between gap-3">
                <p className="text-sm text-gray-500">
                  Showing page {page + 1} of {Math.max(totalPages, 1)}
                  {' '}({totalElements} notifications)
                </p>

                <div className="flex gap-2">
                  <button
                      onClick={goToPreviousPage}
                      disabled={page === 0 || loading}
                      aria-label="Previous page"
                      className="rounded-lg border border-gray-200 bg-white p-2 text-gray-600 transition hover:bg-gray-50 disabled:opacity-40"
                  >
                    <ChevronLeft size={20} />
                  </button>

                  <button
                      onClick={goToNextPage}
                      disabled={
                          page + 1 >= totalPages ||
                          totalPages === 0 ||
                          loading
                      }
                      aria-label="Next page"
                      className="rounded-lg border border-gray-200 bg-white p-2 text-gray-600 transition hover:bg-gray-50 disabled:opacity-40"
                  >
                    <ChevronRight size={20} />
                  </button>
                </div>
              </div>
          )}
        </div>
      </div>
  )
}
