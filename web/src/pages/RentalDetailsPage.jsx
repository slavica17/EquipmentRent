import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { ArrowLeft } from 'lucide-react'
import { rentalsApi } from '../api/rentalsApi'
import { formatDateTime, formatDuration, formatPrice } from '../utils/format'
import './RentalDetailsPage.css'

/** Koliko minuta se naplaćuje: od početka termina do kraja termina (ili do vraćanja, ako je kasnije) */
function billedMinutes(r) {
  const start = new Date(r.startAt)
  const planned = new Date(r.endAt)
  const until = r.returnedAt ? new Date(r.returnedAt) : new Date()
  const end = until > planned ? until : planned
  return Math.round((end - start) / 60000)
}

export default function RentalDetailsPage() {
  const { id } = useParams()
  const [state, setState] = useState({ status: 'loading', rental: null, error: '' })

  useEffect(() => {
    let cancelled = false

    function load() {
      rentalsApi.get(id)
        .then((rental) => {
          if (!cancelled) setState({ status: 'ready', rental, error: '' })
        })
        .catch((err) => {
          if (!cancelled) setState({ status: 'error', rental: null, error: err.message })
        })
    }

    load()
    // Dok je iznajmljivanje aktivno, cena raste, pa je osvežavamo na 30 sekundi
    const timer = setInterval(load, 30000)
    return () => {
      cancelled = true
      clearInterval(timer)
    }
  }, [id])

  const { status, rental: r, error } = state
  const active = r?.status === 'ACTIVE'

  return (
    <>
      <div className="details-header">
        <Link to="/iznajmljivanje" className="details-back" aria-label="Nazad">
          <ArrowLeft size={22} />
        </Link>
        <h1 className="page-title details-title">Detalji iznajmljivanja</h1>
      </div>

      {status === 'loading' && <p className="details-message">Učitavanje...</p>}
      {status === 'error' && <p className="details-message">{error}</p>}

      {status === 'ready' && (
        <>
          <section className="details-photos">
            <h2 className="details-photos-title">Fotografije pri vraćanju</h2>
            {r.returnPhotoUrls.length > 0 ? (
              <div className="details-photos-row">
                {r.returnPhotoUrls.map((url) => (
                  <a key={url} href={url} target="_blank" rel="noreferrer">
                    <img src={url} alt="Vraćena oprema" />
                  </a>
                ))}
              </div>
            ) : (
              <p className="details-muted">
                {active ? 'Oprema još nije vraćena.' : 'Nema fotografija.'}
              </p>
            )}
          </section>

          <section className="details-card">
            <div className="details-card-head">
              <h2 className="details-equipment">{r.equipmentName}</h2>
              <span className={`details-status ${active ? 'details-status--active' : 'details-status--done'}`}>
                {active ? 'Aktivno' : 'Završena'}
              </span>
            </div>

            <dl className="details-rows">
              <dt>Oprema</dt>
              <dd>{r.equipmentName}</dd>

              <dt>Korisnik</dt>
              <dd>{r.user ? `${r.user.firstName} ${r.user.lastName}` : '—'}</dd>

              <dt>Kontakt</dt>
              <dd>{r.user?.email ?? '—'}</dd>

              <dt>Telefon</dt>
              <dd>{r.user?.phone ?? '—'}</dd>

              <dt>Početak</dt>
              <dd>{formatDateTime(r.startAt)}</dd>

              <dt>Završetak</dt>
              <dd>{r.returnedAt ? formatDateTime(r.returnedAt) : '—'}</dd>

              <dt>Trajanje</dt>
              <dd>{formatDuration(billedMinutes(r))}</dd>
            </dl>

            <div className="details-price">
              {active ? 'Trenutna cena' : 'Ukupna cena'} {formatPrice(r.totalPrice ?? 0)}
            </div>
          </section>
        </>
      )}
    </>
  )
}