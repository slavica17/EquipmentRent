import { request } from './client'

export const profileApi = {
  get: () => request('/me'),
  update: (data) => request('/me/profile', { method: 'PUT', body: data }),
  changePassword: (data) => request('/me/password', { method: 'POST', body: data }),
}