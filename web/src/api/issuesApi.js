import { request } from './client'

export const issuesApi = {
  list: () => request('/issues'),
  get: (id) => request(`/issues/${id}`),
  /** decision: 'MAINTENANCE' | 'DISABLED' | 'NO_CHANGE' */
  decide: (id, decision) => request(`/issues/${id}/decision`, { method: 'POST', body: { decision } }),
}