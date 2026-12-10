
import {
  createContext,
  useContext,
  useState,
  type ReactNode,
} from 'react'
import api from '../services/api'

type UserRole = 'CUSTOMER' | 'ADMIN'

type AuthUser = {
  userId: number
  name: string
  email: string
  role: UserRole
}

type LoginResponse = {
  token: string
  tokenType: string
  expiresIn: number
  userId: number
  name: string
  email: string
  role: UserRole
}

type RegisterRequest = {
  name: string
  email: string
  mobileNumber: string
  password: string
}

type AuthContextType = {
  user: AuthUser | null
  isAuthenticated: boolean
  login: (loginId: string, password: string) => Promise<AuthUser>
  register: (data: RegisterRequest) => Promise<void>
  logout: () => void
}

const AuthContext = createContext<AuthContextType | undefined>(undefined)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<AuthUser | null>(() => {
    const savedUser = sessionStorage.getItem('booknestUser')
    return savedUser ? JSON.parse(savedUser) as AuthUser : null
  })

  const login = async (loginId: string, password: string) => {
    const response = await api.post<LoginResponse>('/auth/login', {
      loginId,
      password,
    })

    const data = response.data

    const loggedInUser: AuthUser = {
      userId: data.userId,
      name: data.name,
      email: data.email,
      role: data.role,
    }

    sessionStorage.setItem('accessToken', data.token)
    sessionStorage.setItem('booknestUser', JSON.stringify(loggedInUser))

    setUser(loggedInUser)

    return loggedInUser
  }

  const register = async (data: RegisterRequest) => {
    await api.post('/auth/register', data)
  }

  const logout = () => {
    sessionStorage.removeItem('accessToken')
    sessionStorage.removeItem('booknestUser')
    setUser(null)
  }

  return (
    <AuthContext.Provider
      value={{
        user,
        isAuthenticated: Boolean(user),
        login,
        register,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  const context = useContext(AuthContext)

  if (!context) {
    throw new Error('useAuth must be used inside AuthProvider')
  }

  return context
}
