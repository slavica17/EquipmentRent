import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { ChevronRight, Search } from 'lucide-react'
import { rentalsApi } from '../api/rentalsApi'
import { formatPrice, formatSlot } from '../utils/format'
import './RentalsPage.css'

const FILTERS = [
  { key: 'ALL', label: 'Sva' },
  { key: 'ACTIVE', label: 'Aktivna' },
  { key: 'FINISHED', label: 'Završena' },
]

export default function RentalsPage() {
  const [state, setState] = useState({ status: 'loading', items: [], error: '' })
  const [reloadKey, setReloadKey] = useState(0)
  const [query, setQuery] = useState('')
  const [filter, setFilter] = useState('ALL')

  useEffect(() => {
    let cancelled = false
    rentalsApi.list()
      .then((all) => {
        // "Iznajmljivanje" su samo ona koja su stvarno počela (aktivna i završena)
        const rentals = all.filter((r) => r.status === 'ACTIVE' || r.status === 'FINISHED')
        if (!cancelled) setState({ status: 'ready', items: rentals, error: '' })
      })
      .catch((err) => {
        if (!cancelled) setState({ status: 'error', items: [], error: err.message })
      })
    return () => {
      cancelled = true
    }
  }, [reloadKey])

  function retry() {
    setState((prev) => ({ ...prev, status: 'loading' }))
    setReloadKey((key) => key + 1)
  }

  const search = query.trim().toLowerCase()
  const visible = state.items.filter((r) => {
    if (filter !== 'ALL' && r.status !== filter) return false
    const person = r.user ? `${r.user.firstName} ${r.user.lastName}` : ''
    return (
      person.toLowerCase().includes(search) || r.equipmentName.toLowerCase().includes(search)
    )
  })

  return (
    <>
      <h1 className="page-title">Sva iznajmljivanja</h1>

      <div className="search-box rentals-search">
        <Search size={22} />
        <input
          placeholder="Pretraži korisnika ili opremu"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
        />
      </div>

      <div className="rentals-filters">
        {FILTERS.map((f) => (
          <button
            key={f.key}
            type="button"
            className={`rentals-chip${filter === f.key ? ' rentals-chip--on' : ''}`}
            onClick={() => setFilter(f.key)}
          >
            {f.label}
          </button>
        ))}
      </div>

      {state.status === 'loading' && <p className="rentals-message">Učitavanje...</p>}

      {state.status === 'error' && (
        <div className="rentals-message">
          <p>{state.error}</p>
          <button className="btn btn-primary" onClick={retry}>Pokušaj ponovo</button>
        </div>
      )}

      {state.status === 'ready' && state.items.length === 0 && (
        <p className="rentals-message">Još nema iznajmljivanja.</p>
      )}

      {state.status === 'ready' && state.items.length > 0 && visible.length === 0 && (
        <p className="rentals-message">Nema rezultata za traženu pretragu.</p>
      )}

      <ul className="rentals-list">
        {visible.map((r) => {
          const active = r.status === 'ACTIVE'
          return (
            <li key={r.id} className="rental-card">
              <div className="rental-head">
                <span className="rental-name">{r.equipmentName}</span>
                <span className={`rental-status ${active ? 'rental-status--active' : 'rental-status--done'}`}>
                  {active ? 'Aktivno' : 'Završeno'}
                </span>
              </div>
              <div className="rental-meta">
                {r.user ? `${r.user.firstName} ${r.user.lastName}` : 'Nepoznat korisnik'}
              </div>
              <div className="rental-meta">
                {active ? 'Aktivno iznajmljivanje' : formatSlot(r.startAt, r.endAt)}
              </div>
              <div className="rental-foot">
                <span className="rental-price">
                  {active ? `Trenutna cena ${formatPrice(r.totalPrice ?? 0)}` : formatPrice(r.totalPrice ?? 0)}
                </span>
                <Link to={`/iznajmljivanje/${r.id}`} className="rental-details">
                  Detalji <ChevronRight size={14} />
                </Link>
              </div>
            </li>
          )
        })}
      </ul>
    </>
  )
}