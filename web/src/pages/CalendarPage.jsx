import { useEffect, useState } from 'react'
import { Camera, ChevronLeft, ChevronRight, Clock } from 'lucide-react'
import { equipmentApi } from '../api/equipmentApi'
import { rentalsApi } from '../api/rentalsApi'
import { formatDate, formatTime } from '../utils/format'
import './CalendarPage.css'

const MONTHS = [
  'Januar', 'Februar', 'Mart', 'April', 'Maj', 'Jun',
  'Jul', 'Avgust', 'Septembar', 'Oktobar', 'Novembar', 'Decembar',
]
const WEEKDAYS = ['Pon', 'Uto', 'Sre', 'Čet', 'Pet', 'Sub', 'Ned']
const STATUS_LABEL = { RESERVED: 'Rezervisano', ACTIVE: 'Aktivno', FINISHED: 'Završeno' }

function startOfDay(date) {
  return new Date(date.getFullYear(), date.getMonth(), date.getDate())
}

function sameDay(a, b) {
  return startOfDay(a).getTime() === startOfDay(b).getTime()
}

/** Da li rezervacija "dodiruje" dati dan (počinje, završava se ili traje tog dana) */
function coversDay(reservation, day) {
  const dayStart = startOfDay(day)
  const dayEnd = new Date(dayStart.getFullYear(), dayStart.getMonth(), dayStart.getDate() + 1)
  return new Date(reservation.startAt) < dayEnd && new Date(reservation.endAt) > dayStart
}

export default function CalendarPage() {
  const today = new Date()
  const [data, setData] = useState({ status: 'loading', reservations: [], equipment: [], error: '' })
  const [month, setMonth] = useState(new Date(today.getFullYear(), today.getMonth(), 1))
  const [selected, setSelected] = useState(startOfDay(today))
  const [equipmentId, setEquipmentId] = useState('')

  useEffect(() => {
    let cancelled = false
    Promise.all([rentalsApi.list(), equipmentApi.list()])
      .then(([reservations, equipment]) => {
        if (cancelled) return
        // Istekle rezervacije se ne prikazuju u kalendaru
        const shown = reservations.filter((r) => r.status !== 'EXPIRED')
        setData({ status: 'ready', reservations: shown, equipment, error: '' })
      })
      .catch((err) => {
        if (!cancelled) setData({ status: 'error', reservations: [], equipment: [], error: err.message })
      })
    return () => {
      cancelled = true
    }
  }, [])

  const filtered = data.reservations.filter(
    (r) => equipmentId === '' || r.equipmentId === Number(equipmentId),
  )

  // Dani u mesecu, sa praznim ćelijama na početku (nedelja počinje od ponedeljka)
  const year = month.getFullYear()
  const monthIndex = month.getMonth()
  const offset = (new Date(year, monthIndex, 1).getDay() + 6) % 7
  const daysInMonth = new Date(year, monthIndex + 1, 0).getDate()
  const cells = [
    ...Array(offset).fill(null),
    ...Array.from({ length: daysInMonth }, (_, i) => new Date(year, monthIndex, i + 1)),
  ]

  const dayReservations = filtered
    .filter((r) => coversDay(r, selected))
    .sort((a, b) => new Date(a.startAt) - new Date(b.startAt))

  function changeMonth(delta) {
    setMonth(new Date(year, monthIndex + delta, 1))
  }

  return (
    <>
      <h1 className="page-title">Kalendar rezervacija</h1>

      <div className="cal-toolbar">
        <div className="cal-month">
          <button type="button" onClick={() => changeMonth(-1)} aria-label="Prethodni mesec">
            <ChevronLeft size={18} />
          </button>
          <span>{MONTHS[monthIndex]} {year}</span>
          <button type="button" onClick={() => changeMonth(1)} aria-label="Sledeći mesec">
            <ChevronRight size={18} />
          </button>
        </div>

        <select
          className="cal-select"
          value={equipmentId}
          onChange={(e) => setEquipmentId(e.target.value)}
        >
          <option value="">Sva oprema</option>
          {data.equipment.map((item) => (
            <option key={item.id} value={item.id}>{item.name}</option>
          ))}
        </select>
      </div>

      {data.status === 'loading' && <p className="cal-message">Učitavanje...</p>}
      {data.status === 'error' && <p className="cal-message">{data.error}</p>}

      {data.status === 'ready' && (
        <>
          <div className="cal-layout">
            <div className="cal-grid">
              {WEEKDAYS.map((w) => (
                <div key={w} className="cal-weekday">{w}</div>
              ))}

              {cells.map((day, index) => {
                if (!day) return <div key={`empty-${index}`} />
                const isSelected = sameDay(day, selected)
                const hasReservation = filtered.some((r) => coversDay(r, day))
                let cls = 'cal-day'
                if (hasReservation) cls += ' cal-day--marked'
                if (isSelected) cls += ' cal-day--selected'
                return (
                  <button key={day.getDate()} type="button" className={cls} onClick={() => setSelected(day)}>
                    {day.getDate()}
                  </button>
                )
              })}
            </div>

            <ul className="cal-legend">
              <li><span className="cal-dot cal-dot--selected" /> Izabran dan</li>
              <li><span className="cal-dot cal-dot--marked" /> Dan sa rezervacijom</li>
            </ul>
          </div>

          <h2 className="cal-day-title">
            Rezervacije za {formatDate(selected.toISOString())}
          </h2>

          {dayReservations.length === 0 && (
            <p className="cal-message">Nema rezervacija za izabrani dan.</p>
          )}

          <ul className="cal-reservations">
            {dayReservations.map((r) => (
              <li key={r.id} className="cal-reservation">
                <div className="cal-reservation-line">
                  <Camera size={18} />
                  <span className="cal-reservation-name">{r.equipmentName}</span>
                  <span className="cal-reservation-status">{STATUS_LABEL[r.status]}</span>
                </div>
                <div className="cal-reservation-user">
                  {r.user ? `${r.user.firstName} ${r.user.lastName}` : ''}
                </div>
                <div className="cal-reservation-line cal-reservation-time">
                  <Clock size={16} />
                  {formatTime(r.startAt)} - {formatTime(r.endAt)}
                </div>
              </li>
            ))}
          </ul>
        </>
      )}
    </>
  )
}