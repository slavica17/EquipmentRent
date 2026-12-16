import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { ArrowLeft } from 'lucide-react'
import { issuesApi } from '../api/issuesApi'
import { formatDateTime } from '../utils/format'
import './IssueDetailsPage.css'

const DECISIONS = [
  { value: 'MAINTENANCE', label: 'Pošalji na održavanje' },
  { value: 'DISABLED', label: 'Isključi iz sistema' },
  { value: 'NO_CHANGE', label: 'Bez promene' },
]

export default function IssueDetailsPage() {
  const { id } = useParams()
  const [state, setState] = useState({ status: 'loading', issue: null, error: '' })
  const [decision, setDecision] = useState('MAINTENANCE')
  const [saving, setSaving] = useState(false)
  const [saveError, setSaveError] = useState('')

  useEffect(() => {
    let cancelled = false
    issuesApi.get(id)
      .then((issue) => {
        if (cancelled) return
        setState({ status: 'ready', issue, error: '' })
        if (issue.decision) setDecision(issue.decision)
      })
      .catch((err) => {
        if (!cancelled) setState({ status: 'error', issue: null, error: err.message })
      })
    return () => {
      cancelled = true
    }
  }, [id])

  async function save() {
    setSaving(true)
    setSaveError('')
    try {
      const updated = await issuesApi.decide(id, decision)
      setState({ status: 'ready', issue: updated, error: '' })
    } catch (err) {
      setSaveError(err.message)
    } finally {
      setSaving(false)
    }
  }

  const { status, issue, error } = state
  const processed = issue?.status === 'PROCESSED'

  return (
    <>
      <div className="idetails-header">
        <Link to="/problemi" className="idetails-back" aria-label="Nazad">
          <ArrowLeft size={22} />
        </Link>
        <h1 className="page-title idetails-title">Detalji prijavljenog problema</h1>
        {issue && (
          <span className={`idetails-status ${processed ? 'idetails-status--done' : 'idetails-status--new'}`}>
            {processed ? 'Obrađena' : 'Nova'}
          </span>
        )}
      </div>

      {status === 'loading' && <p className="idetails-muted">Učitavanje...</p>}
      {status === 'error' && <p className="idetails-muted">{error}</p>}

      {status === 'ready' && (
        <>
          <div className="idetails-top">
            <section className="idetails-card idetails-info">
              <div className="idetails-info-head">
                <img src={issue.equipmentPhotoUrl} alt={issue.equipmentName} />
                <div>
                  <h2 className="idetails-equipment">{issue.equipmentName}</h2>
                  <div className="idetails-meta">
                    {issue.user ? `${issue.user.firstName} ${issue.user.lastName}` : 'Nepoznat korisnik'}
                  </div>
                  <div className="idetails-meta">Prijavljeno: {formatDateTime(issue.createdAt)}</div>
                </div>
              </div>
              <p className="idetails-description">{issue.description}</p>
            </section>

            <section className="idetails-card idetails-decision">
              <h2 className="idetails-card-title">Odluka o prijavi</h2>

              {DECISIONS.map((d) => (
                <label key={d.value} className="idetails-radio">
                  <input
                    type="radio"
                    name="decision"
                    value={d.value}
                    checked={decision === d.value}
                    disabled={processed}
                    onChange={() => setDecision(d.value)}
                  />
                  {d.label}
                </label>
              ))}

              {saveError && <p className="idetails-error">{saveError}</p>}
              {processed && <p className="idetails-ok">Prijava je obrađena.</p>}

              {!processed && (
                <button type="button" className="btn btn-primary idetails-save" onClick={save} disabled={saving}>
                  Sačuvaj
                </button>
              )}
            </section>
          </div>

          <section className="idetails-card idetails-photos">
            <div className="idetails-photos-col">
              <h2 className="idetails-card-title">Fotografije uz prijavu</h2>
              <div className="idetails-photos-row">
                <a href={issue.photoUrl} target="_blank" rel="noreferrer">
                  <img src={issue.photoUrl} alt="Fotografija uz prijavu" />
                </a>
              </div>
            </div>

            <div className="idetails-photos-col idetails-photos-col--right">
              <h2 className="idetails-card-title">Fotografije sa poslednjeg vraćanja</h2>
              {issue.lastReturnPhotoUrls.length > 0 ? (
                <div className="idetails-photos-row">
                  {issue.lastReturnPhotoUrls.map((url) => (
                    <a key={url} href={url} target="_blank" rel="noreferrer">
                      <img src={url} alt="Fotografija sa vraćanja" />
                    </a>
                  ))}
                </div>
              ) : (
                <p className="idetails-muted">Ova oprema još nije vraćana.</p>
              )}
            </div>
          </section>
        </>
      )}
    </>
  )
}