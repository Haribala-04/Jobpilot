import api from './api'

export const searchJobs = (params) => api.get('/jobs', { params }).then((r) => r.data)
export const getJobFilters = () => api.get('/jobs/filters').then((r) => r.data)
export const getRecommended = (limit = 10) => api.get('/jobs/recommended', { params: { limit } }).then((r) => r.data)
export const compareJobs = (ids) => api.get('/jobs/compare', { params: { ids: ids.join(',') } }).then((r) => r.data)
export const getJob = (id) => api.get(`/jobs/${id}`).then((r) => r.data)
export const getJobMatch = (id) => api.get(`/jobs/${id}/match`).then((r) => r.data)
export const getCompanies = () => api.get('/companies').then((r) => r.data)
export const getSavedJobs = () => api.get('/saved-jobs').then((r) => r.data)
export const saveJob = (jobId) => api.post(`/saved-jobs/${jobId}`)
export const unsaveJob = (jobId) => api.delete(`/saved-jobs/${jobId}`)
