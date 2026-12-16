import api from './api'

export const listNotifications = (unreadOnly = false) =>
  api.get('/notifications', { params: { unreadOnly } }).then((r) => r.data)
export const getUnreadCount = () => api.get('/notifications/unread-count').then((r) => r.data)
export const markNotificationRead = (id) => api.put(`/notifications/${id}/read`)
export const markAllNotificationsRead = () => api.put('/notifications/read-all')
export const getPreferences = () => api.get('/preferences').then((r) => r.data)
export const updatePreferences = (payload) => api.put('/preferences', payload).then((r) => r.data)
export const getWatchlist = () => api.get('/watchlist').then((r) => r.data)
export const addToWatchlist = (companyId) => api.post(`/watchlist/${companyId}`)
export const removeFromWatchlist = (companyId) => api.delete(`/watchlist/${companyId}`)
