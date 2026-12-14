import { request } from './client'

export const authApi = {
  login: (username, password) =>
    request('/auth/login', {
      method: 'POST',
      body: { username, password, client: 'WEB' },
    }),
  me: () => request('/me'),
}
