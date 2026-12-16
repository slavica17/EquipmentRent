const priceFormat = new Intl.NumberFormat('sr-RS', { maximumFractionDigits: 2 })

/** 1000 → "1.000 RSD" */
export function formatPrice(value) {
  return `${priceFormat.format(value)} RSD`
}

const pad = (n) => String(n).padStart(2, '0')

/** "2026-12-24T09:00:00Z" → "24.12.2026." (u lokalnom vremenu) */
export function formatDate(iso) {
  const d = new Date(iso)
  return `${pad(d.getDate())}.${pad(d.getMonth() + 1)}.${d.getFullYear()}.`
}

/** → "10:00" */
export function formatTime(iso) {
  const d = new Date(iso)
  return `${pad(d.getHours())}:${pad(d.getMinutes())}`
}

/** "24.12.2026. 10:00 - 12:00", a ako prelazi u drugi dan, prikaže oba datuma */
export function formatSlot(startIso, endIso) {
  if (formatDate(startIso) === formatDate(endIso)) {
    return `${formatDate(startIso)} ${formatTime(startIso)} - ${formatTime(endIso)}`
  }
  return `${formatDate(startIso)} ${formatTime(startIso)} - ${formatDate(endIso)} ${formatTime(endIso)}`
}

/** "24.12.2026. 10:00" */
export function formatDateTime(iso) {
  return `${formatDate(iso)} ${formatTime(iso)}`
}

/** 120 → "2h", 90 → "1h 30min", 45 → "45min" */
export function formatDuration(minutes) {
  const h = Math.floor(minutes / 60)
  const m = minutes % 60
  if (h === 0) return `${m}min`
  if (m === 0) return `${h}h`
  return `${h}h ${m}min`
}