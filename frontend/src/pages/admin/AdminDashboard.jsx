import { Link } from 'react-router-dom'
import { Briefcase, Building2, Kanban, Users, Archive, CheckCircle2 } from 'lucide-react'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { buttonVariants } from '@/components/ui/button'
import PageHeader from '@/components/common/PageHeader'
import ErrorState from '@/components/common/ErrorState'
import StatCard from '@/components/dashboard/StatCard'
import SimpleBarChart from '@/components/dashboard/BarChartCard'
import { useAsync } from '@/hooks/useAsync'
import { getAdminStats } from '@/services/adminService'
import { formatDateTime, statusLabel, titleCase } from '@/utils/format'

const toRows = (obj, labeler = (k) => k) => Object.entries(obj ?? {}).map(([k, v]) => ({ name: labeler(k), value: v }))

export default function AdminDashboard() {
  const { data, loading, error, reload } = useAsync(getAdminStats, [])
  if (error) return <ErrorState message={error} onRetry={reload} />
  const empty = (rows) => rows.length === 0 || rows.every((r) => r.value === 0)
  const charts = data && [
    ['Applications by status', 'Statuses set by job seekers', toRows(data.applicationsByStatus, statusLabel), 'Applications'],
    ['Jobs by source', 'Where collected jobs came from', toRows(data.jobsBySource), 'Jobs'],
    ['Jobs by verification status', 'Result of the latest verification', toRows(data.jobsByVerification, titleCase), 'Jobs'],
  ]
  return (
    <div>
      <PageHeader
        title="Platform overview"
        description={data?.lastCollectionAt ? `Last job collection: ${formatDateTime(data.lastCollectionAt)}` : 'No job collection has run yet.'}
        actions={<Link to="/admin/sources" className={buttonVariants()}>Manage sources</Link>}
      />
      <div className="grid grid-cols-2 gap-3 lg:grid-cols-3 xl:grid-cols-6">
        <StatCard icon={Users} label="Users" value={data?.totalUsers} loading={loading} />
        <StatCard icon={Building2} label="Companies" value={data?.totalCompanies} loading={loading} />
        <StatCard icon={Briefcase} label="Total jobs" value={data?.totalJobs} loading={loading} />
        <StatCard icon={CheckCircle2} label="Active jobs" value={data?.activeJobs} loading={loading} />
        <StatCard icon={Archive} label="Expired jobs" value={data?.expiredJobs} loading={loading} />
        <StatCard icon={Kanban} label="Applications" value={data?.totalApplications} loading={loading} />
      </div>
      <div className="mt-6 grid gap-6 xl:grid-cols-3">
        {charts?.map(([title, desc, rows, label]) => (
          <Card key={title}>
            <CardHeader>
              <CardTitle>{title}</CardTitle>
              <CardDescription>{desc}</CardDescription>
            </CardHeader>
            <CardContent>
              {empty(rows) ? <p className="py-10 text-center text-sm text-muted-foreground">No data yet.</p> : <SimpleBarChart data={rows} horizontal multicolor height={Math.max(200, rows.length * 44)} valueLabel={label} />}
            </CardContent>
          </Card>
        ))}
      </div>
    </div>
  )
}
