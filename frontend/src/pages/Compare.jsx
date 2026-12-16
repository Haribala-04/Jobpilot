import { Link, useSearchParams } from 'react-router-dom'
import { ArrowLeft, ExternalLink, GitCompare } from 'lucide-react'
import { buttonVariants } from '@/components/ui/button'
import { Skeleton } from '@/components/ui/skeleton'
import PageHeader from '@/components/common/PageHeader'
import EmptyState from '@/components/common/EmptyState'
import ErrorState from '@/components/common/ErrorState'
import MatchBadge from '@/components/common/MatchBadge'
import SkillChips from '@/components/common/SkillChips'
import VerificationBadge from '@/components/common/VerificationBadge'
import { useAsync } from '@/hooks/useAsync'
import { compareJobs } from '@/services/jobService'
import { experienceLabel, formatDate, formatSalary, workModeLabel } from '@/utils/format'

export default function Compare() {
  const [params] = useSearchParams()
  const ids = (params.get('ids') ?? '').split(',').map((x) => x.trim()).filter(Boolean)
  const valid = ids.length >= 2 && ids.length <= 4
  const { data, loading, error, reload } = useAsync(() => (valid ? compareJobs(ids) : Promise.resolve([])), [params.get('ids')])

  const back = (
    <Link to="/app/jobs" className={buttonVariants({ variant: 'outline' })}>
      <ArrowLeft aria-hidden="true" /> Back to jobs
    </Link>
  )

  if (!valid) {
    return (
      <EmptyState
        icon={GitCompare}
        title="Pick 2 to 4 jobs to compare"
        description="Tick the Compare box on job cards, then use the Compare button that appears at the bottom of the page."
        action={back}
      />
    )
  }
  if (error) return <ErrorState message={error} onRetry={reload} />
  if (loading || !data) return <Skeleton className="h-96 w-full" />

  const rows = [
    ['Match', (d) => <MatchBadge percent={d.match?.matchPercent ?? d.summary.matchPercent} size={48} />],
    ['Eligibility', (d) => d.match?.eligibility ?? d.summary.eligibility ?? 'Unknown'],
    ['Location', (d) => d.summary.location],
    ['Work mode', (d) => workModeLabel(d.summary.workMode)],
    ['Employment type', (d) => d.summary.employmentType],
    ['Experience', (d) => experienceLabel(d.summary.experienceMinYears, d.summary.experienceMaxYears)],
    ['Salary', (d) => formatSalary(d.summary.salaryMin, d.summary.salaryMax, d.summary.salaryCurrency)],
    ['Qualification', (d) => d.qualificationRequired],
    ['Posted', (d) => formatDate(d.summary.postedAt)],
    ['Required skills', (d) => <SkillChips skills={d.summary.requiredSkills} />],
    ['Skills you are missing', (d) => <SkillChips skills={d.match?.missingSkills ?? []} variant="danger" emptyText="None" />],
    ['Verification', (d) => <VerificationBadge status={d.summary.verificationStatus} />],
    ['Last verified', (d) => formatDate(d.summary.lastVerifiedAt)],
    [
      'Apply',
      (d) =>
        d.summary.applicationUrl ? (
          <a href={d.summary.applicationUrl} target="_blank" rel="noopener noreferrer" className={buttonVariants({ size: 'sm' })}>
            Original posting <ExternalLink aria-hidden="true" />
          </a>
        ) : null,
    ],
  ]

  return (
    <div>
      <PageHeader title="Compare jobs" description="Side-by-side view of the jobs you picked." actions={back} />
      <div className="overflow-x-auto rounded-[14px] border bg-card">
        <table className="w-full min-w-[40rem] text-left text-sm">
          <thead>
            <tr className="border-b">
              <th scope="col" className="w-40 p-4"><span className="sr-only">Field</span></th>
              {data.map((d) => (
                <th key={d.summary.id} scope="col" className="min-w-52 p-4 align-top">
                  <Link to={`/app/jobs/${d.summary.id}`} className="font-display text-base font-semibold hover:text-primary">
                    {d.summary.title}
                  </Link>
                  <p className="mt-0.5 text-sm font-normal text-muted-foreground">{d.summary.companyName}</p>
                </th>
              ))}
            </tr>
          </thead>
          <tbody className="divide-y">
            {rows.map(([label, render]) => (
              <tr key={label}>
                <th scope="row" className="p-4 align-top text-sm font-medium text-muted-foreground">{label}</th>
                {data.map((d) => (
                  <td key={d.summary.id} className="p-4 align-top">{render(d) || <span className="text-muted-foreground">Not stated</span>}</td>
                ))}
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}
