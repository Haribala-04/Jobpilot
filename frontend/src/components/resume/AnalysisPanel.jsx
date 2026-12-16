import { CircleCheck, CircleX, Lightbulb } from 'lucide-react'
import { Progress } from '@/components/ui/progress'
import SkillChips from '@/components/common/SkillChips'

export default function AnalysisPanel({ analysis }) {
  const present = analysis.checklist.filter((c) => c.present).length
  return (
    <div className="space-y-6">
      <div>
        <div className="mb-2 flex items-baseline justify-between">
          <h4 className="font-display font-semibold">Resume completeness</h4>
          <span className="text-sm text-muted-foreground">
            {present} of {analysis.checklist.length} sections found ({analysis.completenessPercent}%)
          </span>
        </div>
        <Progress value={analysis.completenessPercent} label="Resume completeness" />
        <ul className="mt-3 grid gap-1.5 sm:grid-cols-2">
          {analysis.checklist.map((c) => (
            <li key={c.label} className="flex items-center gap-2 text-sm">
              {c.present ? (
                <CircleCheck className="size-4 text-success" aria-label="Found" />
              ) : (
                <CircleX className="size-4 text-danger" aria-label="Missing" />
              )}
              {c.label}
            </li>
          ))}
        </ul>
        <p className="mt-3 text-xs text-muted-foreground">
          {analysis.note || 'This is a checklist of what your resume contains. It is not a prediction of hiring or selection outcomes.'}
        </p>
      </div>

      {analysis.strengths?.length > 0 && (
        <div>
          <h4 className="mb-2 font-display font-semibold">Strengths</h4>
          <ul className="space-y-1.5 text-sm">
            {analysis.strengths.map((s) => (
              <li key={s} className="flex gap-2">
                <CircleCheck className="mt-0.5 size-4 shrink-0 text-success" aria-hidden="true" />
                {s}
              </li>
            ))}
          </ul>
        </div>
      )}

      <div>
        <h4 className="mb-2 font-display font-semibold">Skills detected</h4>
        <SkillChips skills={analysis.detectedSkills} variant="default" emptyText="No known skills were detected." />
      </div>

      <div>
        <h4 className="mb-2 font-display font-semibold">Keywords worth adding</h4>
        <SkillChips skills={analysis.missingKeywords} variant="warning" emptyText="No missing keywords for your target roles." />
        <p className="mt-1.5 text-xs text-muted-foreground">Only add keywords for skills you actually have.</p>
      </div>

      {analysis.suggestions?.length > 0 && (
        <div>
          <h4 className="mb-2 font-display font-semibold">Suggestions</h4>
          <ul className="space-y-1.5 text-sm">
            {analysis.suggestions.map((s) => (
              <li key={s} className="flex gap-2">
                <Lightbulb className="mt-0.5 size-4 shrink-0 text-warning" aria-hidden="true" />
                {s}
              </li>
            ))}
          </ul>
        </div>
      )}
    </div>
  )
}
