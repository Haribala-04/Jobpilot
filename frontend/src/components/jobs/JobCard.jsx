import { Link } from 'react-router-dom'
import { Bookmark, BookmarkCheck, Briefcase, Calendar, ExternalLink, MapPin, Wallet, Wifi } from 'lucide-react'
import { Card } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { buttonVariants } from '@/components/ui/button'
import VerificationBadge from '@/components/common/VerificationBadge'
import MatchBadge from '@/components/common/MatchBadge'
import SkillChips from '@/components/common/SkillChips'
import { cn } from '@/utils/cn'
import { experienceLabel, formatDate, formatSalary, workModeLabel } from '@/utils/format'

function Meta({ icon: Icon, children }) {
  return (
    <span className="inline-flex items-center gap-1.5">
      <Icon className="size-3.5 shrink-0" aria-hidden="true" />
      {children}
    </span>
  )
}

export default function JobCard({ job, onToggleSave, compareSelected, onToggleCompare, savingId }) {
  const salary = formatSalary(job.salaryMin, job.salaryMax, job.salaryCurrency)
  const inactive = job.status && job.status !== 'ACTIVE'
  return (
    <Card className={cn('p-5 transition-shadow hover:shadow-md', inactive && 'opacity-80')}>
      <article aria-label={`${job.title} at ${job.companyName}`}>
        <div className="flex items-start justify-between gap-4">
          <div className="min-w-0">
            <h3 className="text-lg font-semibold leading-snug">
              <Link to={`/app/jobs/${job.id}`} className="hover:text-primary">
                {job.title}
              </Link>
            </h3>
            <p className="mt-0.5 text-sm font-medium text-muted-foreground">{job.companyName}</p>
          </div>
          <MatchBadge percent={job.matchPercent} />
        </div>

        <div className="mt-3 flex flex-wrap gap-x-4 gap-y-1.5 text-[13px] text-muted-foreground">
          {job.location && <Meta icon={MapPin}>{job.location}</Meta>}
          <Meta icon={Wifi}>{workModeLabel(job.workMode)}</Meta>
          <Meta icon={Briefcase}>{experienceLabel(job.experienceMinYears, job.experienceMaxYears)}</Meta>
          {salary && <Meta icon={Wallet}>{salary}</Meta>}
          <Meta icon={Calendar}>Posted {formatDate(job.postedAt)}</Meta>
        </div>

        {job.eligibility === 'NOT_ELIGIBLE' && (
          <Badge variant="danger" className="mt-3">
            Does not meet a mandatory requirement
          </Badge>
        )}
        {inactive && (
          <Badge variant="danger" className="mt-3">
            {job.status === 'EXPIRED' ? 'Posting expired' : 'Posting unavailable'}
          </Badge>
        )}

        <div className="mt-3">
          <SkillChips skills={job.requiredSkills} max={6} emptyText="No required skills detected" />
        </div>

        <div className="mt-4 flex flex-wrap items-center justify-between gap-x-4 gap-y-3 border-t pt-3">
          <div className="flex min-w-0 flex-1 flex-wrap items-center gap-x-3 gap-y-1.5 text-xs text-muted-foreground">
            <VerificationBadge status={job.verificationStatus} />
            <span>
              {job.sourceName}
              {job.sourceOfficial ? ' (official source)' : ' (not an official source)'}
            </span>
            <span>Last verified: {formatDate(job.lastVerifiedAt)}</span>
          </div>
          <div className="flex shrink-0 items-center gap-2">
            {onToggleCompare && (
              <label className="inline-flex cursor-pointer items-center gap-1.5 text-[13px] font-medium">
                <input
                  type="checkbox"
                  className="size-4 accent-[var(--primary)]"
                  checked={Boolean(compareSelected)}
                  onChange={() => onToggleCompare(job.id)}
                />
                Compare
              </label>
            )}
            {onToggleSave && (
              <button
                type="button"
                onClick={() => onToggleSave(job)}
                disabled={savingId === job.id}
                aria-pressed={job.saved}
                aria-label={job.saved ? `Remove ${job.title} from saved jobs` : `Save ${job.title}`}
                className={cn(
                  'inline-flex size-8 items-center justify-center rounded-lg border transition-colors hover:bg-muted disabled:opacity-50',
                  job.saved && 'border-primary/40 bg-accent text-accent-foreground',
                )}
              >
                {job.saved ? <BookmarkCheck className="size-4" /> : <Bookmark className="size-4" />}
              </button>
            )}
            {job.applicationUrl && (
              <a
                href={job.applicationUrl}
                target="_blank"
                rel="noopener noreferrer"
                className={buttonVariants({ size: 'sm' })}
              >
                Apply <ExternalLink aria-hidden="true" />
                <span className="sr-only"> on the original posting (opens in a new tab)</span>
              </a>
            )}
          </div>
        </div>
      </article>
    </Card>
  )
}
