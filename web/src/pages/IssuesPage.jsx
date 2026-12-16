import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { ChevronRight, Search } from 'lucide-react'
import { issuesApi } from '../api/issuesApi'
import { formatDateTime } from '../utils/format'
import './IssuesPage.css'

export default function IssuesPage() {
  const [state, setState] = useState({ status: 'loading', items: [], error: '' })
  const [reloadKey, setReloadKey] = useState(0)
  const [query, setQuery] = useState('')

  useEffect(() => {
    let cancelled = false
    issuesApi.list()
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
  const visible = state.items.filter((issue) => {
    const person = issue.user ? `${issue.user.firstName} ${issue.user.lastName}` : ''
    return (
      person.toLowerCase().includes(search) || issue.equipmentName.toLowerCase().includes(search)
    )
  })

  return (
    <>
      <h1 className="page-title">Prijavljeni problemi</h1>

      <div className="search-box issues-search">
        <Search size={22} />
        <input
          placeholder="Pretraži korisnika ili opremu"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
        />
      </div>

      {state.status === 'loading' && <p className="issues-message">Učitavanje...</p>}

      {state.status === 'error' && (
        <div className="issues-message">
          <p>{state.error}</p>
          <button className="btn btn-primary" onClick={retry}>Pokušaj ponovo</button>
        </div>
      )}

      {state.status === 'ready' && state.items.length === 0 && (
        <p className="issues-message">Nema prijavljenih problema.</p>
      )}

      {state.status === 'ready' && state.items.length > 0 && visible.length === 0 && (
        <p className="issues-message">Nema rezultata za traženu pretragu.</p>
      )}

      <ul className="issues-list">
        {visible.map((issue) => {
          const isNew = issue.status === 'NEW'
          return (
            <li key={issue.id} className="issue-card">
              <div className="issue-head">
                <span className="issue-name">{issue.equipmentName}</span>
                <span className={`issue-status ${isNew ? 'issue-status--new' : 'issue-status--done'}`}>
                  {isNew ? 'Nova' : 'Obrađena'}
                </span>
              </div>
              <div className="issue-meta">
                {issue.user ? `${issue.user.firstName} ${issue.user.lastName}` : 'Nepoznat korisnik'}
              </div>
              <div className="issue-meta">Prijavljeno: {formatDateTime(issue.createdAt)}</div>
              <div className="issue-foot">
                <span className="issue-description">{issue.description}</span>
                <Link to={`/problemi/${issue.id}`} className="issue-details">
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