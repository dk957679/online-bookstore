
import { useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { BookOpen, LockKeyhole, Mail, ArrowRight } from 'lucide-react'
import { useAuth } from '../context/AuthContext'

export default function Login() {
  const { login } = useAuth()
  const navigate = useNavigate()

  const [loginId, setLoginId] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    setError('')
    setLoading(true)

    try {
      const loggedInUser = await login(loginId.trim(), password)

      if (loggedInUser.role === 'ADMIN') {
        navigate('/admin/dashboard', { replace: true })
      } else {
        navigate('/customer/dashboard', { replace: true })
      }
    } catch {
      setError('Invalid email/mobile number or password.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="flex min-h-screen items-center justify-center bg-[#faf9f6] px-5 py-12">
      <div className="w-full max-w-md">
        <Link to="/" className="mb-8 flex items-center justify-center gap-2">
          <span className="rounded-xl bg-[#e87942] p-2.5 text-white">
            <BookOpen size={24} />
          </span>
          <span className="text-2xl font-extrabold">
            Book<span className="text-[#e87942]">Nest.</span>
          </span>
        </Link>

        <div className="rounded-3xl border border-[#eeece6] bg-white p-7 shadow-xl sm:p-9">
          <div className="mb-7 text-center">
            <p className="text-xs font-bold uppercase tracking-[0.2em] text-[#e87942]">
              Welcome back
            </p>
            <h1 className="mt-2 text-3xl font-extrabold">Sign in</h1>
            <p className="mt-2 text-sm text-[#858b96]">
              Continue your reading journey with BookNest.
            </p>
          </div>

          <form onSubmit={handleSubmit} className="space-y-5">
            <div>
              <label className="mb-2 block text-sm font-bold">
                Email or mobile number
              </label>
              <div className="flex items-center rounded-xl border border-[#e8e5de] px-3 focus-within:border-[#e87942]">
                <Mail size={18} className="text-[#9298a3]" />
                <input
                  required
                  value={loginId}
                  onChange={(event) => setLoginId(event.target.value)}
                  placeholder="Enter email or mobile number"
                  className="w-full bg-transparent px-3 py-3.5 text-sm outline-none"
                />
              </div>
            </div>

            <div>
              <label className="mb-2 block text-sm font-bold">Password</label>
              <div className="flex items-center rounded-xl border border-[#e8e5de] px-3 focus-within:border-[#e87942]">
                <LockKeyhole size={18} className="text-[#9298a3]" />
                <input
                  required
                  type="password"
                  value={password}
                  onChange={(event) => setPassword(event.target.value)}
                  placeholder="Enter your password"
                  className="w-full bg-transparent px-3 py-3.5 text-sm outline-none"
                />
              </div>
            </div>

            {error && (
              <p role="alert" className="rounded-lg bg-red-50 p-3 text-sm text-red-600">
                {error}
              </p>
            )}

            <button
              type="submit"
              disabled={loading}
              className="flex w-full items-center justify-center gap-2 rounded-xl bg-[#172033] py-3.5 text-sm font-bold text-white transition hover:bg-[#e87942] disabled:opacity-60"
            >
              {loading ? 'Signing in...' : 'Sign in'}
              {!loading && <ArrowRight size={17} />}
            </button>
          </form>

          <p className="mt-7 text-center text-sm text-[#858b96]">
            New to BookNest?{' '}
            <Link to="/register" className="font-bold text-[#e87942]">
              Create an account
            </Link>
          </p>
        </div>

        <p className="mt-6 text-center text-xs text-[#9298a3]">
          <Link to="/" className="hover:text-[#e87942]">← Back to bookstore</Link>
        </p>
      </div>
    </div>
  )
}
