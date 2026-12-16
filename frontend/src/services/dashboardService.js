import api from './api'

export const getDashboardSummary = () => api.get('/dashboard/summary').then((r) => r.data)
export const getSkillGap = (jobId) => api.get('/skill-gap', { params: { jobId } }).then((r) => r.data)
export const getOverallSkillGap = () => api.get('/skill-gap/overall').then((r) => r.data)
