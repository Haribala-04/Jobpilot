import { CircleCheck, CircleX, Info } from 'lucide-react'
import { Badge } from '@/components/ui/badge'
import { Progress } from '@/components/ui/progress'
import MatchBadge from '@/components/common/MatchBadge'
import SkillChips from '@/components/common/SkillChips'
import { matchColor } from '@/utils/format'

const LABELS = {
  STRONG: { text: 'Strong match', variant: 'success' },
  GOOD: { text: 'Good match', variant: 'default' },
  FAIR: { text: 'Fair match', variant: 'warning' },
  LOW: { text: 'Low match', variant: 'danger' },
  NOT_ELIGIBLE: { text: 'Not eligible', variant: 'danger' },
}

const ELIGIBILITY = {
  ELIGIBLE: { text: 'Eligible', variant: 'success' },
  PARTIAL: { text: 'Partly eligible', variant: 'warning' },
  NOT_ELIGIBLE: { text: 'Not eligible', variant: 'danger' },
}

export default function MatchBreakdown({ match }) {
  if (!match) {
    return (
      <p className="flex items-start gap-2 text-sm text-muted-foreground">
        <Info className="mt-0.5 size-4 shrink-0" aria-hidden="true" />
        Add skills to your profile or upload a resume to see how well you match this job.
      </p>
    )
  }
  const label = LABELS[match.label] ?? LABELS.FAIR
  const elig = ELIGIBILITY[match.eligibility] ?? ELIGIBILITY.PARTIAL
  return (
    <div className="space-y-5">
      <div className="flex items-center gap-4">
        <MatchBadge percent={match.matchPercent} size={76} />
        <div className="space-y-1.5">
          <Badge variant={label.variant}>{label.text}</Badge>
          <div>
            <Badge variant={elig.variant}>{elig.text}</Badge>
          </div>
        </div>
      </div>

      {match.eligibilityReasons?.length > 0 && (
        <div>
          <h4 className="mb-1.5 text-sm font-semibold">Eligibility notes</h4>
          <ul className="space-y-1 text-sm text-muted-foreground">
            {match.eligibilityReasons.map((r) => (
              <li key={r} className="flex gap-2">
                <Info className="mt-0.5 size-4 shrink-0 text-warning" aria-hidden="true" />
                {r}
              </li>
            ))}
          </ul>
        </div>
      )}

      {match.reasons?.length > 0 && (
        <div>
          <h4 className="mb-1.5 text-sm font-semibold">Why this score</h4>
          <ul className="space-y-1 text-sm text-muted-foreground">
            {match.reasons.map((r) => (
              <li key={r} className="flex gap-2">
                <CircleCheck className="mt-0.5 size-4 shrink-0 text-success" aria-hidden="true" />
                {r}
              </li>
            ))}
          </ul>
        </div>
      )}

      <div className="space-y-3">
        <div>
          <h4 className="mb-1.5 flex items-center gap-1.5 text-sm font-semibold">
            <CircleCheck className="size-4 text-success" aria-hidden="true" /> Skills you have
          </h4>
          <SkillChips skills={match.matchedSkills} variant="success" emptyText="No required skills matched yet" />
          {match.matchedPreferredSkills?.length > 0 && (
            <div className="mt-2">
              <p className="mb-1 text-xs text-muted-foreground">Preferred skills you have</p>
              <SkillChips skills={match.matchedPreferredSkills} variant="success" />
            </div>
          )}
        </div>
        <div>
          <h4 className="mb-1.5 flex items-center gap-1.5 text-sm font-semibold">
            <CircleX className="size-4 text-danger" aria-hidden="true" /> Skills to add
          </h4>
          <SkillChips skills={match.missingSkills} variant="danger" emptyText="You cover every required skill" />
        </div>
      </div>

      {match.breakdown?.length > 0 && (
        <div>
          <h4 className="mb-2 text-sm font-semibold">How the score is built</h4>
          <ul className="space-y-2.5">
            {match.breakdown.map((f) => (
              <li key={f.name}>
                <div className="mb-1 flex items-center justify-between text-[13px]">
                  <span>{f.name}</span>
                  <span className="text-muted-foreground">
                    {Number(f.points).toFixed(1)} / {f.weight}
                  </span>
                </div>
                <Progress value={f.score * 100} color={matchColor(f.score * 100)} label={`${f.name} score`} />
              </li>
            ))}
          </ul>
          <p className="mt-2 text-xs text-muted-foreground">
            Scores come from a fixed, weighted formula. Missing job details are treated as neutral, not as a mismatch.
          </p>
        </div>
      )}
    </div>
  )
}
