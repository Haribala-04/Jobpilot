import api from './api'

export const listApplications = (status) =>
  api.get('/applications', { params: status ? { status } : undefined }).then((r) => r.data)
export const createApplication = (payload) => api.post('/applications', payload).then((r) => r.data)
export const updateApplication = (id, payload) => api.put(`/applications/${id}`, payload).then((r) => r.data)
export const deleteApplication = (id) => api.delete(`/applications/${id}`)
export const getApplicationHistory = (id) => api.get(`/applications/${id}/history`).then((r) => r.data)
