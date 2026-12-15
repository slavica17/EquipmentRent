import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { Pencil, Plus, Search } from 'lucide-react'
import { equipmentApi } from '../api/equipmentApi'
import StatusBadge from '../components/ui/StatusBadge'
import { formatPrice } from '../utils/format'
import './EquipmentPage.css'

export default function EquipmentPage() {
  const [state, setState] = useState({ status: 'loading', items: [], error: '' })
  const [reloadKey, setReloadKey] = useState(0)
  const [query, setQuery] = useState('')

  useEffect(() => {
    let cancelled = false
    equipmentApi.list()
      .then((items) => {
        if (!cancelled) setState({ status: 'ready', items, error: '' })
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
  const visible = state.items.filter(
    (item) =>
      item.name.toLowerCase().includes(search) || item.type.toLowerCase().includes(search),
  )

  return (
    <>
      <div className="equipment-toolbar">
        <div className="search-box">
          <Search size={22} />
          <input
            placeholder="Pretraži opremu"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
          />
        </div>
        <Link to="/oprema/dodaj" className="btn btn-primary equipment-add">
          <Plus size={20} />
          Dodaj
        </Link>
      </div>

      {state.status === 'loading' && <p className="equipment-message">Učitavanje...</p>}

      {state.status === 'error' && (
        <div className="equipment-message">
          <p>{state.error}</p>
          <button className="btn btn-primary" onClick={retry}>Pokušaj ponovo</button>
        </div>
      )}

      {state.status === 'ready' && state.items.length === 0 && (
        <p className="equipment-message">Nema opreme u sistemu.</p>
      )}

      {state.status === 'ready' && state.items.length > 0 && visible.length === 0 && (
        <p className="equipment-message">Nema rezultata za traženu pretragu.</p>
      )}

      {visible.length > 0 && (
        <ul className="equipment-list">
          {visible.map((item) => (
            <li key={item.id} className="equipment-row">
              <img className="equipment-photo" src={item.photoUrl} alt={item.name} />
              <div className="equipment-info">
                <div className="equipment-name">{item.name}</div>
                <div className="equipment-meta">
                  {item.type} - {formatPrice(item.pricePerHour)}/h
                </div>
              </div>
              <StatusBadge status={item.status} />
              <Link
                to={`/oprema/${item.id}/izmena`}
                className="equipment-edit"
                aria-label={`Izmeni ${item.name}`}
              >
                <Pencil size={22} />
              </Link>
            </li>
          ))}
        </ul>
      )}
    </>
  )
}