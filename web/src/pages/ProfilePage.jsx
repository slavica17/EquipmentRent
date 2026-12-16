import { useEffect, useState } from 'react'
import { Eye, EyeOff, Lock, TriangleAlert, UserRound } from 'lucide-react'
import { profileApi } from '../api/profileApi'
import './ProfilePage.css'

const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
const PHONE_RE = /^[0-9+\-/ ]{6,20}$/

function PasswordInput({ label, value, onChange, invalid }) {
  const [visible, setVisible] = useState(false)
  return (
    <label className="profile-label">
      {label}
      <span className={`pw-field${invalid ? ' pw-field--error' : ''}`}>
        <Lock size={15} className="pw-lock" />
        <input
          type={visible ? 'text' : 'password'}
          value={value}
          onChange={(e) => onChange(e.target.value)}
          autoComplete="off"
        />
        <button type="button" onClick={() => setVisible((v) => !v)} aria-label="Prikaži ili sakrij lozinku">
          {visible ? <Eye size={18} /> : <EyeOff size={18} />}
        </button>
      </span>
    </label>
  )
}

export default function ProfilePage() {
  const [loadError, setLoadError] = useState('')
  const [form, setForm] = useState(null)
  const [fieldErrors, setFieldErrors] = useState({})
  const [profileMessage, setProfileMessage] = useState({ type: '', text: '' })
  const [saving, setSaving] = useState(false)

  const [pw, setPw] = useState({ current: '', next: '', confirm: '' })
  const [pwError, setPwError] = useState('')
  const [pwSuccess, setPwSuccess] = useState('')
  const [pwSaving, setPwSaving] = useState(false)

  useEffect(() => {
    let cancelled = false
    profileApi.get()
      .then((u) => {
        if (!cancelled) {
          setForm({ firstName: u.firstName, lastName: u.lastName, phone: u.phone, email: u.email })
        }
      })
      .catch((err) => {
        if (!cancelled) setLoadError(err.message)
      })
    return () => {
      cancelled = true
    }
  }, [])

  function setField(name, value) {
    setForm((prev) => ({ ...prev, [name]: value }))
  }

  async function saveProfile(e) {
    e.preventDefault()
    const errors = {}
    if (!form.firstName.trim()) errors.firstName = 'Unesite ime.'
    if (!form.lastName.trim()) errors.lastName = 'Unesite prezime.'
    if (!PHONE_RE.test(form.phone.trim())) errors.phone = 'Telefon nije u ispravnom formatu.'
    if (!EMAIL_RE.test(form.email.trim())) errors.email = 'Email nije u ispravnom formatu.'
    setFieldErrors(errors)
    setProfileMessage({ type: '', text: '' })
    if (Object.keys(errors).length > 0) return

    setSaving(true)
    try {
      await profileApi.update({
        firstName: form.firstName.trim(),
        lastName: form.lastName.trim(),
        phone: form.phone.trim(),
        email: form.email.trim(),
      })
      setProfileMessage({ type: 'ok', text: 'Izmene su sačuvane.' })
    } catch (err) {
      setProfileMessage({ type: 'error', text: err.message })
    } finally {
      setSaving(false)
    }
  }

  async function changePassword(e) {
    e.preventDefault()
    setPwSuccess('')
    if (!pw.current || !pw.next || !pw.confirm) {
      setPwError('Popunite sva polja.')
      return
    }
    if (pw.next.length < 8) {
      setPwError('Lozinka mora imati najmanje 8 karaktera.')
      return
    }
    if (pw.next !== pw.confirm) {
      setPwError('Lozinke se ne poklapaju.')
      return
    }
    setPwError('')
    setPwSaving(true)
    try {
      await profileApi.changePassword({
        currentPassword: pw.current,
        newPassword: pw.next,
        confirmPassword: pw.confirm,
      })
      setPw({ current: '', next: '', confirm: '' })
      setPwSuccess('Lozinka je promenjena.')
    } catch (err) {
      setPwError(err.message)
    } finally {
      setPwSaving(false)
    }
  }

  if (loadError) return <p className="profile-message">{loadError}</p>
  if (!form) return <p className="profile-message">Učitavanje...</p>

  const textFields = [
    ['firstName', 'Ime'],
    ['lastName', 'Prezime'],
    ['phone', 'Telefon'],
    ['email', 'Email'],
  ]

  return (
    <>
      <h1 className="page-title">Moj profil</h1>

      <div className="profile-layout">
        <form className="profile-card" onSubmit={saveProfile} noValidate>
          <div className="profile-head">
            <div className="profile-avatar"><UserRound size={34} /></div>
            <div className="profile-name">{form.firstName} {form.lastName}</div>
            <div className="profile-role">Administrator sistema</div>
          </div>

          <h2 className="profile-section">Lični podaci</h2>

          <div className="profile-fields">
            {textFields.map(([name, label]) => (
              <label key={name} className="profile-label">
                {label}
                <span className="profile-input-wrap">
                  <input
                    className={fieldErrors[name] ? 'profile-input profile-input--error' : 'profile-input'}
                    value={form[name]}
                    onChange={(e) => setField(name, e.target.value)}
                  />
                  {fieldErrors[name] && <span className="profile-error">{fieldErrors[name]}</span>}
                </span>
              </label>
            ))}
          </div>

          {profileMessage.text && (
            <p className={profileMessage.type === 'ok' ? 'profile-ok' : 'profile-error profile-error--center'}>
              {profileMessage.text}
            </p>
          )}

          <button type="submit" className="btn btn-primary profile-submit" disabled={saving}>
            Sačuvaj izmene
          </button>
        </form>

        <form className="profile-card profile-card--password" onSubmit={changePassword} noValidate>
          <h2 className="profile-card-title">Promena lozinke</h2>

          <PasswordInput
            label="Trenutna lozinka"
            value={pw.current}
            onChange={(v) => setPw((p) => ({ ...p, current: v }))}
            invalid={!!pwError}
          />
          <PasswordInput
            label="Nova lozinka"
            value={pw.next}
            onChange={(v) => setPw((p) => ({ ...p, next: v }))}
            invalid={!!pwError}
          />
          <PasswordInput
            label="Potvrda lozinke"
            value={pw.confirm}
            onChange={(v) => setPw((p) => ({ ...p, confirm: v }))}
            invalid={!!pwError}
          />

          {pwError && (
            <p className="profile-alert">
              <TriangleAlert size={14} />
              {pwError}
            </p>
          )}
          {pwSuccess && <p className="profile-ok">{pwSuccess}</p>}

          <button type="submit" className="btn btn-primary profile-submit" disabled={pwSaving}>
            Promeni
          </button>
        </form>
      </div>
    </>
  )
}