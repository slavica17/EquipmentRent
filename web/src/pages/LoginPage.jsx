import { useState } from 'react'
import { Navigate } from 'react-router-dom'
import { Camera, Eye, EyeOff, LogIn } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import './LoginPage.css'

export default function LoginPage() {
  const { user, login } = useAuth()
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [showPassword, setShowPassword] = useState(false)

  if (user) return <Navigate to="/oprema" replace />

  async function handleSubmit(e) {
    e.preventDefault()
    setError('')
    setSubmitting(true)
    try {
      await login(username.trim(), password)
    } catch (err) {
      setError(err.message)
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div className="login-page">
      <header className="login-brand">
        <Camera size={28} />
        <span>Fakultetska oprema</span>
      </header>

      <form className="login-card" onSubmit={handleSubmit} noValidate>
        <LogIn className="login-icon" size={44} />
        <h1>Dobro došli!</h1>
        <p className="login-subtitle">Prijavite se na sistem za iznajmljivanje opreme</p>

        <input
          className={`field ${error ? 'field--error' : ''}`}
          placeholder="Unesite korisničko ime"
          autoComplete="username"
          value={username}
          onChange={(e) => setUsername(e.target.value)}
        />
       <div className="password-field">
      <input
        className={`field ${error ? 'field--error' : ''}`}
        type={showPassword ? 'text' : 'password'}
        placeholder="Unesite lozinku"
        autoComplete="current-password"
        value={password}
        onChange={(e) => setPassword(e.target.value)}
      />
      <button
        type="button"
        className="password-toggle"
        onClick={() => setShowPassword((prev) => !prev)}
        aria-label={showPassword ? 'Sakrij lozinku' : 'Prikaži lozinku'}
      >
        {showPassword ? <Eye size={22} /> : <EyeOff size={22} />}
      </button>
    </div>

        {error && <p className="login-error" role="alert">{error}</p>}

        <div className="login-actions">
          <button className="btn btn-primary" type="submit" disabled={submitting}>
            Prijavi se
          </button>
        </div>
      </form>
    </div>
  )
}
