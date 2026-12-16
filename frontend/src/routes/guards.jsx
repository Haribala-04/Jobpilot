import { Navigate, Outlet, useLocation } from 'react-router-dom'
import LoadingScreen from '@/components/common/LoadingScreen'
import { useAuth } from '@/hooks/useAuth'
import { homePath } from '@/utils/paths'

/** Requires a signed-in user. */
export function ProtectedRoute() {
  const { isAuthenticated, loading } = useAuth()
  const location = useLocation()
  if (loading) return <LoadingScreen />
  if (!isAuthenticated) return <Navigate to="/login" replace state={{ from: location.pathname + location.search }} />
  return <Outlet />
}

/** Requires one of the given roles; everyone else is sent to their own home. */
export function RoleRoute({ role }) {
  const { user } = useAuth()
  if (user?.role !== role) return <Navigate to={homePath(user)} replace />
  return <Outlet />
}

/** Login/register pages: signed-in users go straight to their dashboard. */
export function GuestRoute() {
  const { isAuthenticated, loading, user } = useAuth()
  if (loading) return <LoadingScreen />
  if (isAuthenticated) return <Navigate to={homePath(user)} replace />
  return <Outlet />
}
