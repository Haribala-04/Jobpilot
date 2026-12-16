import { Archive, Copy, Database, LayoutDashboard, Building2, ScrollText, ShieldCheck, Users, ArrowLeft, Briefcase } from 'lucide-react'
import Shell from '@/components/layout/Shell'

const TITLES = {
  '/admin/dashboard': 'Platform overview',
  '/admin/users': 'Users',
  '/admin/companies': 'Companies',
  '/admin/sources': 'Job sources',
  '/admin/collection-logs': 'Collection logs',
  '/admin/verification-logs': 'Verification logs',
  '/admin/duplicates': 'Duplicate jobs',
  '/admin/expired': 'Expired jobs',
}

const GROUPS = [
  {
    items: [
      { to: '/admin/dashboard', label: 'Overview', icon: LayoutDashboard },
      { to: '/admin/users', label: 'Users', icon: Users },
    ],
  },
  {
    label: 'Job pipeline',
    items: [
      { to: '/admin/companies', label: 'Companies', icon: Building2 },
      { to: '/admin/sources', label: 'Sources', icon: Database },
      { to: '/admin/collection-logs', label: 'Collection logs', icon: ScrollText },
      { to: '/admin/verification-logs', label: 'Verification logs', icon: ShieldCheck },
      { to: '/admin/duplicates', label: 'Duplicates', icon: Copy },
      { to: '/admin/expired', label: 'Expired jobs', icon: Archive },
    ],
  },
  {
    label: 'Switch',
    items: [
      { to: '/app/dashboard', label: 'Job seeker view', icon: Briefcase },
      { to: '/', label: 'Landing page', icon: ArrowLeft, end: true },
    ],
  },
]

export default function AdminLayout() {
  return <Shell groups={GROUPS} areaLabel="Administration" titles={TITLES} />
}
