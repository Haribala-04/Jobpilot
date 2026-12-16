import { Link } from 'react-router-dom'
import { ArrowRight, Bookmark, Briefcase, CalendarPlus, FileText, Send, Sparkles, Target, User } from 'lucide-react'
import { Card, CardContent, CardHeader, CardTitle, CardDescription } from '@/components/ui/card'
import { buttonVariants } from '@/components/ui/button'
import PageHeader from '@/components/common/PageHeader'
import ErrorState from '@/components/common/ErrorState'
import EmptyState from '@/components/common/EmptyState'
import StatCard from '@/components/dashboard/StatCard'
import SimpleBarChart from '@/components/dashboard/BarChartCard'
import JobList, { JobListSkeleton } from '@/components/jobs/JobList'
import { useAsync } from '@/hooks/useAsync'
import { useAuth } from '@/hooks/useAuth'
import { useSaveJob } from '@/hooks/useSaveJob'
import { getDashboardSummary } from '@/services/dashboardService'
import { APPLICATION_STATUSES } from '@/utils/constants'
import { statusLabel } from '@/utils/format'

export default function Dashboard() {
  const { user } = useAuth()
  const { data, loading, error, reload, setData } = useAsync(getDashboardSummary, [])

  const { toggleSave, savingId } = useSaveJob((id, saved) =>
    setData((d) => {
      if (!d) return d
      const patch = (list) => list.map((j) => (j.id === id ? { ...j, saved } : j))
      return { ...d, recommended: patch(d.recommended), recent: patch(d.recent), highMatch: patch(d.highMatch), savedJobs: d.savedJobs + (saved ? 1 : -1) }
    }),
  )

  if (error) return <ErrorState message={error} onRetry={reload} />

  const progress = data ? APPLICATION_STATUSES.map((s) => ({ name: statusLabel(s), value: data.applicationProgress?.[s] ?? 0 })) : []
  const hasProgress = progress.some((p) => p.value > 0)
  const missing = (data?.topMissingSkills ?? []).map((s) => ({ name: s.skill, value: s.count }))
  const firstName = user?.fullName?.split(' ')[0]

  return (
    <div>
      <PageHeader
        title={firstName ? `Hello, ${firstName}` : 'Dashboard'}
        description="Here is what is new and what fits you best."
        actions={
          <Link to="/app/jobs" className={buttonVariants()}>
            Browse all jobs <ArrowRight aria-hidden="true" />
          </Link>
        }
      />

      {data && (!data.hasResume || !data.profileComplete) && (
        <Card className="mb-6 border-primary/30 bg-accent p-4">
          <div className="flex flex-wrap items-center gap-4">
            <Sparkles className="size-6 text-accent-foreground" aria-hidden="true" />
            <p className="min-w-0 flex-1 text-sm text-accent-foreground">
              Matches get sharper with more detail.{' '}
              {!data.hasResume && !data.profileComplete
                ? 'Upload a resume and complete your profile to see accurate scores.'
                : !data.hasResume
                  ? 'Upload a resume to see accurate scores.'
                  : 'Complete your profile to see accurate scores.'}
            </p>
            <div className="flex gap-2">
              {!data.hasResume && (
                <Link to="/app/resume" className={buttonVariants({ size: 'sm' })}>
                  <FileText aria-hidden="true" /> Upload resume
                </Link>
              )}
              {!data.profileComplete && (
                <Link to="/app/profile" className={buttonVariants({ size: 'sm', variant: 'outline' })}>
                  <User aria-hidden="true" /> Edit profile
                </Link>
              )}
            </div>
          </div>
        </Card>
      )}

      <div className="grid grid-cols-2 gap-3 lg:grid-cols-5">
        <StatCard icon={Briefcase} label="Available jobs" value={data?.totalJobs} loading={loading} />
        <StatCard icon={Target} label="Matching jobs" value={data?.matchingJobs} loading={loading} />
        <StatCard icon={CalendarPlus} label="New today" value={data?.newToday} loading={loading} />
        <StatCard icon={Bookmark} label="Saved" value={data?.savedJobs} loading={loading} />
        <StatCard icon={Send} label="Applied" value={data?.appliedJobs} loading={loading} />
      </div>

      <div className="mt-8 grid gap-6 xl:grid-cols-[minmax(0,2fr)_minmax(0,1fr)]">
        <section aria-labelledby="rec-h" className="space-y-4">
          <h2 id="rec-h" className="text-xl font-bold">Recommended for you</h2>
          {loading ? (
            <JobListSkeleton count={2} />
          ) : data.recommended.length ? (
            <JobList jobs={data.recommended} onToggleSave={toggleSave} savingId={savingId} />
          ) : (
            <EmptyState
              icon={Briefcase}
              title="No recommendations yet"
              description="Recommendations appear once jobs have been collected and your profile or resume lists some skills. If no jobs exist, an administrator needs to add companies and run a collection."
              action={<Link to="/app/profile" className={buttonVariants({ variant: 'outline' })}>Add skills to profile</Link>}
            />
          )}
        </section>

        <aside className="space-y-6">
          <Card>
            <CardHeader>
              <CardTitle>Application progress</CardTitle>
              <CardDescription>Statuses you have set yourself</CardDescription>
            </CardHeader>
            <CardContent>
              {loading ? null : hasProgress ? (
                <SimpleBarChart data={progress} horizontal height={260} valueLabel="Applications" />
              ) : (
                <p className="py-6 text-center text-sm text-muted-foreground">
                  Nothing tracked yet. Open a job and choose <strong>Track application</strong>.
                </p>
              )}
            </CardContent>
          </Card>
          <Card>
            <CardHeader>
              <CardTitle>Skills to learn next</CardTitle>
              <CardDescription>Most requested skills you do not list yet</CardDescription>
            </CardHeader>
            <CardContent>
              {loading ? null : missing.length ? (
                <>
                  <SimpleBarChart data={missing.slice(0, 6)} horizontal height={230} valueLabel="Jobs asking" />
                  <Link to="/app/skill-gap" className="mt-2 inline-flex items-center gap-1 text-sm font-semibold text-primary hover:underline">
                    See your skill gap <ArrowRight className="size-4" aria-hidden="true" />
                  </Link>
                </>
              ) : (
                <p className="py-6 text-center text-sm text-muted-foreground">No gaps found yet. Add skills and collect jobs to see this.</p>
              )}
            </CardContent>
          </Card>
        </aside>
      </div>

      {!loading && data.highMatch.length > 0 && (
        <section aria-labelledby="hm-h" className="mt-10 space-y-4">
          <h2 id="hm-h" className="text-xl font-bold">High-match opportunities</h2>
          <JobList jobs={data.highMatch} onToggleSave={toggleSave} savingId={savingId} />
        </section>
      )}

      {!loading && data.recent.length > 0 && (
        <section aria-labelledby="rc-h" className="mt-10 space-y-4">
          <h2 id="rc-h" className="text-xl font-bold">Recently added</h2>
          <JobList jobs={data.recent} onToggleSave={toggleSave} savingId={savingId} />
        </section>
      )}
    </div>
  )
}
