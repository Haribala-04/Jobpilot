import { useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { ArrowLeft, Bookmark, BookmarkCheck, Building2, ExternalLink, Eye, EyeOff, Kanban, MapPin, Target } from 'lucide-react'
import { Badge } from '@/components/ui/badge'
import { Button, buttonVariants } from '@/components/ui/button'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Skeleton } from '@/components/ui/skeleton'
import ErrorState from '@/components/common/ErrorState'
import SkillChips from '@/components/common/SkillChips'
import VerificationBadge from '@/components/common/VerificationBadge'
import { VERIFICATION_META } from '@/utils/verification'
import MatchBreakdown from '@/components/jobs/MatchBreakdown'
import ApplicationDialog from '@/components/applications/ApplicationDialog'
import { useAsync } from '@/hooks/useAsync'
import { useToast } from '@/hooks/useToast'
import { getCompanies, getJob, saveJob, unsaveJob } from '@/services/jobService'
import { addToWatchlist, removeFromWatchlist } from '@/services/notificationService'
import { errorMessage } from '@/utils/errors'
import { experienceLabel, formatDate, formatSalary, workModeLabel } from '@/utils/format'

function Fact({ label, children }) {
  return (
    <div>
      <dt className="text-xs font-medium text-muted-foreground">{label}</dt>
      <dd className="mt-0.5 text-sm font-medium">{children || 'Not stated'}</dd>
    </div>
  )
}

export default function JobDetail() {
  const { id } = useParams()
  const toast = useToast()
  const { data, loading, error, reload, setData } = useAsync(() => getJob(id), [id])
  const companies = useAsync(() => getCompanies().catch(() => []), [])
  const [dialog, setDialog] = useState(false)
  const [busy, setBusy] = useState(false)
  const [watchOverride, setWatchOverride] = useState(null)

  if (error) return <ErrorState message={error} onRetry={reload} />
  if (loading || !data) {
    return (
      <div className="space-y-4" aria-busy="true" aria-label="Loading job">
        <Skeleton className="h-10 w-2/3" />
        <Skeleton className="h-64 w-full" />
      </div>
    )
  }

  const { summary: job, match } = data
  const company = (companies.data ?? []).find((c) => c.id === job.companyId)
  const watched = watchOverride ?? company?.watched ?? false
  const salary = formatSalary(job.salaryMin, job.salaryMax, job.salaryCurrency)
  const meta = VERIFICATION_META[job.verificationStatus] ?? VERIFICATION_META.UNVERIFIED

  const toggleSave = async () => {
    setBusy(true)
    try {
      if (job.saved) await unsaveJob(job.id)
      else await saveJob(job.id)
      setData((d) => ({ ...d, summary: { ...d.summary, saved: !job.saved } }))
      toast.success(job.saved ? 'Removed from saved jobs' : 'Job saved')
    } catch (err) {
      toast.error(errorMessage(err))
    } finally {
      setBusy(false)
    }
  }

  const toggleWatch = async () => {
    setBusy(true)
    try {
      if (watched) await removeFromWatchlist(job.companyId)
      else await addToWatchlist(job.companyId)
      setWatchOverride(!watched)
      toast.success(watched ? `Stopped watching ${job.companyName}` : `Watching ${job.companyName}`)
    } catch (err) {
      toast.error(errorMessage(err))
    } finally {
      setBusy(false)
    }
  }

  return (
    <div>
      <Link to="/app/jobs" className="mb-4 inline-flex items-center gap-1.5 text-sm font-medium text-muted-foreground hover:text-foreground">
        <ArrowLeft className="size-4" aria-hidden="true" /> Back to jobs
      </Link>

      <header className="mb-6 flex flex-wrap items-start justify-between gap-4">
        <div className="min-w-0">
          <h1 className="text-2xl font-bold sm:text-3xl">{job.title}</h1>
          <p className="mt-1 flex flex-wrap items-center gap-x-3 gap-y-1 text-muted-foreground">
            <span className="inline-flex items-center gap-1.5 font-medium text-foreground">
              <Building2 className="size-4" aria-hidden="true" /> {job.companyName}
            </span>
            {job.location && (
              <span className="inline-flex items-center gap-1.5">
                <MapPin className="size-4" aria-hidden="true" /> {job.location}
              </span>
            )}
          </p>
        </div>
        <div className="flex flex-wrap gap-2">
          <Button variant="outline" onClick={toggleSave} disabled={busy} aria-pressed={job.saved}>
            {job.saved ? <BookmarkCheck aria-hidden="true" /> : <Bookmark aria-hidden="true" />}
            {job.saved ? 'Saved' : 'Save'}
          </Button>
          {data.applicationId ? (
            <Link to="/app/applications" className={buttonVariants({ variant: 'outline' })}>
              <Kanban aria-hidden="true" /> View in tracker
            </Link>
          ) : (
            <Button variant="outline" onClick={() => setDialog(true)}>
              <Kanban aria-hidden="true" /> Track application
            </Button>
          )}
          {job.applicationUrl && (
            <a href={job.applicationUrl} target="_blank" rel="noopener noreferrer" className={buttonVariants()}>
              Apply on original posting <ExternalLink aria-hidden="true" />
              <span className="sr-only"> (opens in a new tab)</span>
            </a>
          )}
        </div>
      </header>

      {job.status !== 'ACTIVE' && (
        <p role="alert" className="mb-6 rounded-xl bg-danger-bg px-4 py-3 text-sm font-medium text-danger">
          {job.status === 'EXPIRED' ? 'This posting has expired.' : 'This posting could not be found at its source and may be closed.'}
        </p>
      )}

      <div className="grid gap-6 lg:grid-cols-[minmax(0,1fr)_22rem]">
        <div className="space-y-6">
          <Card>
            <CardContent className="grid gap-4 p-5 sm:grid-cols-3">
              <dl className="contents">
                <Fact label="Work mode">{workModeLabel(job.workMode)}</Fact>
                <Fact label="Employment type">{job.employmentType}</Fact>
                <Fact label="Experience">{experienceLabel(job.experienceMinYears, job.experienceMaxYears)}</Fact>
                <Fact label="Salary">{salary}</Fact>
                <Fact label="Qualification">{data.qualificationRequired}</Fact>
                <Fact label="Graduation batch">
                  {data.gradYearMin || data.gradYearMax
                    ? data.gradYearMin === data.gradYearMax || !data.gradYearMax
                      ? `${data.gradYearMin ?? data.gradYearMax}`
                      : `${data.gradYearMin ?? ''} - ${data.gradYearMax}`
                    : null}
                </Fact>
                <Fact label="Posted">{formatDate(job.postedAt)}</Fact>
                <Fact label="First seen by JobPilot">{formatDate(data.firstSeenAt)}</Fact>
              </dl>
            </CardContent>
          </Card>

          <Card>
            <CardHeader>
              <CardTitle>Skills</CardTitle>
            </CardHeader>
            <CardContent className="space-y-3">
              <div>
                <p className="mb-1.5 text-sm font-medium">Required</p>
                <SkillChips skills={job.requiredSkills} emptyText="No required skills detected in the description." />
              </div>
              <div>
                <p className="mb-1.5 text-sm font-medium">Preferred</p>
                <SkillChips skills={job.preferredSkills} emptyText="No preferred skills detected." />
              </div>
            </CardContent>
          </Card>

          <Card>
            <CardHeader>
              <CardTitle>Job description</CardTitle>
            </CardHeader>
            <CardContent>
              <div className="max-w-3xl whitespace-pre-line text-[15px] leading-7">{data.description || 'The source did not provide a description.'}</div>
            </CardContent>
          </Card>
        </div>

        <aside className="space-y-6">
          <Card>
            <CardHeader>
              <CardTitle>Your match</CardTitle>
            </CardHeader>
            <CardContent>
              <MatchBreakdown match={match} />
              <Link to={`/app/skill-gap?jobId=${job.id}`} className={buttonVariants({ variant: 'outline', size: 'sm', className: 'mt-5 w-full' })}>
                <Target aria-hidden="true" /> Skill gap for this job
              </Link>
            </CardContent>
          </Card>

          <Card>
            <CardHeader>
              <CardTitle>Source and verification</CardTitle>
            </CardHeader>
            <CardContent className="space-y-3 text-sm">
              <VerificationBadge status={job.verificationStatus} />
              <p className="text-muted-foreground">{meta.hint}</p>
              <dl className="space-y-2">
                <div className="flex justify-between gap-3">
                  <dt className="text-muted-foreground">Source</dt>
                  <dd className="font-medium">{job.sourceName}</dd>
                </div>
                <div className="flex justify-between gap-3">
                  <dt className="text-muted-foreground">Official source</dt>
                  <dd>
                    <Badge variant={job.sourceOfficial ? 'success' : 'warning'}>{job.sourceOfficial ? 'Yes' : 'No'}</Badge>
                  </dd>
                </div>
                <div className="flex justify-between gap-3">
                  <dt className="text-muted-foreground">Last verified</dt>
                  <dd className="font-medium">{formatDate(job.lastVerifiedAt)}</dd>
                </div>
              </dl>
              <Button variant="outline" size="sm" className="w-full" onClick={toggleWatch} disabled={busy} aria-pressed={watched}>
                {watched ? <EyeOff aria-hidden="true" /> : <Eye aria-hidden="true" />}
                {watched ? 'Stop watching company' : 'Watch this company'}
              </Button>
            </CardContent>
          </Card>
        </aside>
      </div>

      <ApplicationDialog open={dialog} onOpenChange={setDialog} job={job} onSaved={(app) => setData((d) => ({ ...d, applicationId: app.id }))} />
    </div>
  )
}
