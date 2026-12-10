
import { Navigate, Outlet } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

type ProtectedRouteProps = {
  allowedRole?: 'CUSTOMER' | 'ADMIN'
}

export default function ProtectedRoute({
  allowedRole,
}: ProtectedRouteProps) {
  const { user, isAuthenticated } = useAuth()

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />
  }

  if (allowedRole && user?.role !== allowedRole) {
    if (user?.role === 'ADMIN') {
      return <Navigate to="/admin/dashboard" replace />
    }

    return <Navigate to="/customer/dashboard" replace />
  }

  return <Outlet />
}
