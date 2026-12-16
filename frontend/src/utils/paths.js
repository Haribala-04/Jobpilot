export function homePath(user) {
  return user?.role === 'ADMIN' ? '/admin/dashboard' : '/app/dashboard'
}
