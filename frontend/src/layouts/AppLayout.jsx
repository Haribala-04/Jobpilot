import { Bell, Bookmark, Briefcase, Building2, FileText, Kanban, LayoutDashboard, Settings, ShieldCheck, Target, User } from 'lucide-react'
import Shell from '@/components/layout/Shell'
import { useAuth } from '@/hooks/useAuth'

const TITLES = {
  '/app/dashboard': 'Dashboard',
  '/app/jobs': 'Find jobs',
  '/app/jobs/compare': 'Compare jobs',
  '/app/saved': 'Saved jobs',
  '/app/applications': 'Applications',
  '/app/resume': 'Resume',
  '/app/profile': 'Profile',
  '/app/skill-gap': 'Skill gap',
  '/app/watchlist': 'Company watchlist',
  '/app/notifications': 'Notifications',
  '/app/settings': 'Settings',
}

export default function AppLayout() {
  const { user } = useAuth()
  const groups = [
    {
      items: [
        { to: '/app/dashboard', label: 'Dashboard', icon: LayoutDashboard },
        { to: '/app/jobs', label: 'Find jobs', icon: Briefcase, end: true },
        { to: '/app/saved', label: 'Saved jobs', icon: Bookmark },
        { to: '/app/applications', label: 'Applications', icon: Kanban },
      ],
    },
    {
      label: 'Grow',
      items: [
        { to: '/app/resume', label: 'Resume', icon: FileText },
        { to: '/app/skill-gap', label: 'Skill gap', icon: Target },
        { to: '/app/watchlist', label: 'Watchlist', icon: Building2 },
      ],
    },
    {
      label: 'Account',
      items: [
        { to: '/app/profile', label: 'Profile', icon: User },
        { to: '/app/notifications', label: 'Notifications', icon: Bell },
        { to: '/app/settings', label: 'Settings', icon: Settings },
        ...(user?.role === 'ADMIN' ? [{ to: '/admin/dashboard', label: 'Admin area', icon: ShieldCheck }] : []),
      ],
    },
  ]
  return <Shell groups={groups} areaLabel="Job seeker workspace" titles={TITLES} />
}
