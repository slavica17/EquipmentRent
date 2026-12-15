import { request } from './client'

export const equipmentApi = {
  list: () => request('/equipment'),
  get: (id) => request(`/equipment/${id}`),
  types: () => request('/equipment/types'),
  create: (data) => request('/equipment', { method: 'POST', body: data }),
  update: (id, data) => request(`/equipment/${id}`, { method: 'PUT', body: data }),

  /** Otprema fotografiju. Vraća { path, url }. */
  uploadPhoto: (file) => {
    const form = new FormData()
    form.append('photo', file)
    return request('/equipment/photo', { method: 'POST', body: form })
  },
}