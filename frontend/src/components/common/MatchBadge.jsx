import { matchColor } from '@/utils/format'

/** Circular match indicator. Renders "n/a" when the API has no match for the job. */
export default function MatchBadge({ percent, size = 56, label = 'Match' }) {
  const has = percent != null
  const r = (size - 8) / 2
  const c = 2 * Math.PI * r
  const color = matchColor(percent)
  return (
    <div
      className="relative shrink-0"
      style={{ width: size, height: size }}
      role="img"
      aria-label={has ? `${label}: ${percent} percent` : `${label}: not available`}
    >
      <svg width={size} height={size} viewBox={`0 0 ${size} ${size}`} className="-rotate-90">
        <circle cx={size / 2} cy={size / 2} r={r} fill="none" stroke="var(--muted)" strokeWidth="5" />
        {has && (
          <circle
            cx={size / 2}
            cy={size / 2}
            r={r}
            fill="none"
            stroke={color}
            strokeWidth="5"
            strokeLinecap="round"
            strokeDasharray={c}
            strokeDashoffset={c * (1 - percent / 100)}
            style={{ transition: 'stroke-dashoffset 0.6s ease' }}
          />
        )}
      </svg>
      <span className="absolute inset-0 flex items-center justify-center font-display text-sm font-bold" style={{ color: has ? color : undefined }}>
        {has ? `${percent}%` : 'n/a'}
      </span>
    </div>
  )
}
