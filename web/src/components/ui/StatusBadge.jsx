import './StatusBadge.css'

const BADGES = {
  AVAILABLE: { label: 'Dostupno', className: 'badge--available' },
  MAINTENANCE: { label: 'Na održavanju', className: 'badge--maintenance' },
  DISABLED: { label: 'Isključeno', className: 'badge--disabled' },
}

export default function StatusBadge({ status }) {
  const badge = BADGES[status]
  return <span className={`badge ${badge.className}`}>{badge.label}</span>
}