const priceFormat = new Intl.NumberFormat('sr-RS', { maximumFractionDigits: 2 })

/** 1000 → "1.000 RSD" */
export function formatPrice(value) {
  return `${priceFormat.format(value)} RSD`
}