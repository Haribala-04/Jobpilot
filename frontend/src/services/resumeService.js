import api from './api'

export const uploadResume = (file, onProgress) => {
  const form = new FormData()
  form.append('file', file)
  return api
    .post('/resumes', form, {
      headers: { 'Content-Type': 'multipart/form-data' },
      timeout: 60000,
      onUploadProgress: (e) => onProgress?.(e.total ? Math.round((e.loaded / e.total) * 100) : 0),
    })
    .then((r) => r.data)
}
export const listResumes = () => api.get('/resumes').then((r) => r.data)
export const getResume = (id) => api.get(`/resumes/${id}`).then((r) => r.data)
export const reviewResume = (id, payload) => api.put(`/resumes/${id}/review`, payload).then((r) => r.data)
export const activateResume = (id) => api.post(`/resumes/${id}/activate`).then((r) => r.data)
export const deleteResume = (id) => api.delete(`/resumes/${id}`)
export const getResumeAnalysis = (id) => api.get(`/resumes/${id}/analysis`).then((r) => r.data)
