import { lazy, Suspense } from 'react'
import { Navigate, Route, Routes } from 'react-router-dom'
import { GuestRoute, ProtectedRoute, RoleRoute } from './guards'
import AppLayout from '@/layouts/AppLayout'
import AdminLayout from '@/layouts/AdminLayout'
import LoadingScreen from '@/components/common/LoadingScreen'

const Landing = lazy(() => import('@/pages/Landing'))
const Login = lazy(() => import('@/pages/Login'))
const Register = lazy(() => import('@/pages/Register'))
const ForgotPassword = lazy(() => import('@/pages/ForgotPassword'))
const ResetPassword = lazy(() => import('@/pages/ResetPassword'))
const NotFound = lazy(() => import('@/pages/NotFound'))
const Dashboard = lazy(() => import('@/pages/Dashboard'))
const Jobs = lazy(() => import('@/pages/Jobs'))
const JobDetail = lazy(() => import('@/pages/JobDetail'))
const Compare = lazy(() => import('@/pages/Compare'))
const Saved = lazy(() => import('@/pages/Saved'))
const Applications = lazy(() => import('@/pages/Applications'))
const Resume = lazy(() => import('@/pages/Resume'))
const Profile = lazy(() => import('@/pages/Profile'))
const SkillGap = lazy(() => import('@/pages/SkillGap'))
const Watchlist = lazy(() => import('@/pages/Watchlist'))
const Notifications = lazy(() => import('@/pages/Notifications'))
const Settings = lazy(() => import('@/pages/Settings'))
const AdminDashboard = lazy(() => import('@/pages/admin/AdminDashboard'))
const AdminUsers = lazy(() => import('@/pages/admin/AdminUsers'))
const AdminCompanies = lazy(() => import('@/pages/admin/AdminCompanies'))
const AdminSources = lazy(() => import('@/pages/admin/AdminSources'))
const AdminCollectionLogs = lazy(() => import('@/pages/admin/AdminCollectionLogs'))
const AdminVerificationLogs = lazy(() => import('@/pages/admin/AdminVerificationLogs'))
const AdminDuplicates = lazy(() => import('@/pages/admin/AdminDuplicates'))
const AdminExpired = lazy(() => import('@/pages/admin/AdminExpired'))

export default function AppRoutes() {
  return (
    <Suspense fallback={<LoadingScreen />}>
      <Routes>
        <Route path="/" element={<Landing />} />
        <Route element={<GuestRoute />}>
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="/forgot-password" element={<ForgotPassword />} />
        </Route>
        <Route path="/reset-password/:token" element={<ResetPassword />} />

        <Route element={<ProtectedRoute />}>
          <Route path="/app" element={<AppLayout />}>
            <Route index element={<Navigate to="dashboard" replace />} />
            <Route path="dashboard" element={<Dashboard />} />
            <Route path="jobs" element={<Jobs />} />
            <Route path="jobs/compare" element={<Compare />} />
            <Route path="jobs/:id" element={<JobDetail />} />
            <Route path="saved" element={<Saved />} />
            <Route path="applications" element={<Applications />} />
            <Route path="resume" element={<Resume />} />
            <Route path="profile" element={<Profile />} />
            <Route path="skill-gap" element={<SkillGap />} />
            <Route path="watchlist" element={<Watchlist />} />
            <Route path="notifications" element={<Notifications />} />
            <Route path="settings" element={<Settings />} />
          </Route>

          <Route element={<RoleRoute role="ADMIN" />}>
            <Route path="/admin" element={<AdminLayout />}>
              <Route index element={<Navigate to="dashboard" replace />} />
              <Route path="dashboard" element={<AdminDashboard />} />
              <Route path="users" element={<AdminUsers />} />
              <Route path="companies" element={<AdminCompanies />} />
              <Route path="sources" element={<AdminSources />} />
              <Route path="collection-logs" element={<AdminCollectionLogs />} />
              <Route path="verification-logs" element={<AdminVerificationLogs />} />
              <Route path="duplicates" element={<AdminDuplicates />} />
              <Route path="expired" element={<AdminExpired />} />
            </Route>
          </Route>
        </Route>

        <Route path="*" element={<NotFound />} />
      </Routes>
    </Suspense>
  )
}
