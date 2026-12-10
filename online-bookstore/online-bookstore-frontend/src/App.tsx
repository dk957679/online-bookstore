
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'

import BookDetails from './pages/BookDetails'
import { AuthProvider } from './context/AuthContext'
import ProtectedRoute from './components/ProtectedRoute'

import CartPage from './pages/CartPage'
import OrdersPage from './pages/OrdersPage'
import AdminManagement from './pages/AdminManagement'
import AdminOperations from './pages/AdminOperations'
import NotificationsPage from './pages/NotificationsPage'

import HomePage from './pages/HomePage'
import Login from './pages/Login'
import Register from './pages/Register'
import CustomerDashboard from './pages/CustomerDashboard'
import AdminDashboard from './pages/AdminDashboard'

function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Routes>

          {/* Public pages */}
          <Route path="/" element={<HomePage />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="/books/:bookId" element={<BookDetails />} />

          {/* Authenticated pages - CUSTOMER and ADMIN */}
          <Route element={<ProtectedRoute />}>
            <Route path="/notifications" element={<NotificationsPage />} />
          </Route>

          {/* Customer-only pages */}
          <Route element={<ProtectedRoute allowedRole="CUSTOMER" />}>
            <Route path="/cart" element={<CartPage />} />
            <Route path="/orders" element={<OrdersPage />} />
            <Route path="/orders/:orderId" element={<OrdersPage />} />
            <Route
              path="/customer/dashboard"
              element={<CustomerDashboard />}
            />
          </Route>

          {/* Admin-only pages */}
          <Route element={<ProtectedRoute allowedRole="ADMIN" />}>
            <Route path="/admin/dashboard" element={<AdminDashboard />} />
            <Route path="/admin/management" element={<AdminManagement />} />
            <Route path="/admin/operations" element={<AdminOperations />} />
          </Route>

          {/* Unknown URL */}
          <Route path="*" element={<Navigate to="/" replace />} />

        </Routes>
      </AuthProvider>
    </BrowserRouter>
  )
}

export default App
