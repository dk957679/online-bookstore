
import { useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { BookOpen, UserRound, Mail, Phone, LockKeyhole } from 'lucide-react'
import { useAuth } from '../context/AuthContext'

export default function Register() {
  const { register } = useAuth()
  const navigate = useNavigate()

  const [form, setForm] = useState({
    name: '',
    email: '',
    mobileNumber: '',
    password: '',
  })

  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const updateField = (field: keyof typeof form, value: string) => {
    setForm((current) => ({ ...current, [field]: value }))
  }

  const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    setError('')
    setLoading(true)

    try {
      await register(form)
      navigate('/login', {
        replace: true,
        state: { message: 'Registration successful. Please sign in.' },
      })
    } catch {
      setError('Registration failed. Check your details or try another email/mobile number.')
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
              Join our reading community
            </p>
            <h1 className="mt-2 text-3xl font-extrabold">Create account</h1>
            <p className="mt-2 text-sm text-[#858b96]">
              Your next favourite book is waiting for you.
            </p>
          </div>

          <form onSubmit={handleSubmit} className="space-y-4">
            {[
              { field: 'name', label: 'Full name', placeholder: 'Enter your name', icon: UserRound, type: 'text' },
              { field: 'email', label: 'Email address', placeholder: 'you@example.com', icon: Mail, type: 'email' },
              { field: 'mobileNumber', label: 'Mobile number', placeholder: '9876543210', icon: Phone, type: 'tel' },
              { field: 'password', label: 'Password', placeholder: 'At least 8 characters', icon: LockKeyhole, type: 'password' },
            ].map((item) => {
              const Icon = item.icon
              return (
                <div key={item.field}>
                  <label className="mb-2 block text-sm font-bold">{item.label}</label>
                  <div className="flex items-center rounded-xl border border-[#e8e5de] px-3 focus-within:border-[#e87942]">
                    <Icon size={18} className="text-[#9298a3]" />
                    <input
                      required
                      type={item.type}
                      value={form[item.field as keyof typeof form]}
                      onChange={(event) =>
                        updateField(item.field as keyof typeof form, event.target.value)
                      }
                      placeholder={item.placeholder}
                      className="w-full bg-transparent px-3 py-3 text-sm outline-none"
                    />
                  </div>
                </div>
              )
            })}

            {error && (
              <p role="alert" className="rounded-lg bg-red-50 p-3 text-sm text-red-600">
                {error}
              </p>
            )}

            <button
              type="submit"
              disabled={loading}
              className="w-full rounded-xl bg-[#172033] py-3.5 text-sm font-bold text-white transition hover:bg-[#e87942] disabled:opacity-60"
            >
              {loading ? 'Creating account...' : 'Create account'}
            </button>
          </form>

          <p className="mt-6 text-center text-sm text-[#858b96]">
            Already registered?{' '}
            <Link to="/login" className="font-bold text-[#e87942]">Sign in</Link>
          </p>
        </div>
      </div>
    </div>
  )
}
