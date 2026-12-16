import { Badge } from '@/components/ui/badge'

export default function SkillChips({ skills = [], max, variant = 'secondary', emptyText }) {
  if (!skills.length) return emptyText ? <span className="text-sm text-muted-foreground">{emptyText}</span> : null
  const shown = max ? skills.slice(0, max) : skills
  const rest = skills.length - shown.length
  return (
    <ul className="flex flex-wrap gap-1.5" aria-label="Skills">
      {shown.map((s) => (
        <li key={s}>
          <Badge variant={variant}>{s}</Badge>
        </li>
      ))}
      {rest > 0 && (
        <li>
          <Badge variant="outline">+{rest}</Badge>
        </li>
      )}
    </ul>
  )
}
