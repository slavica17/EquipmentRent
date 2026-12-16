import { request } from './client'

export const rentalsApi = {
  /** Sve rezervacije (admin). Opcioni filteri: { equipmentId, status } */
  list: (filters = {}) => {
    const params = new URLSearchParams()
    if (filters.equipmentId) params.set('equipmentId', filters.equipmentId)
    if (filters.status) params.set('status', filters.status)
    const query = params.toString()
    return request(`/reservations${query ? `?${query}` : ''}`)
  },
  get: (id) => request(`/reservations/${id}`),
}