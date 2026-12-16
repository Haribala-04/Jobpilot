import { formatDateTime, statusLabel } from '@/utils/format'

export default function HistoryTimeline({ history = [] }) {
  if (!history.length) return <p className="text-sm text-muted-foreground">No changes recorded yet.</p>
  return (
    <ol className="relative space-y-4 border-l pl-5">
      {history.map((h) => (
        <li key={h.id} className="relative">
          <span className="absolute -left-[26px] top-1.5 size-2.5 rounded-full bg-primary ring-4 ring-card" aria-hidden="true" />
          <p className="text-sm font-semibold">
            {h.fromStatus ? `${statusLabel(h.fromStatus)} → ${statusLabel(h.toStatus)}` : `Started as ${statusLabel(h.toStatus)}`}
          </p>
          {h.note && <p className="text-sm text-muted-foreground">{h.note}</p>}
          <p className="text-xs text-muted-foreground">{formatDateTime(h.changedAt)}</p>
        </li>
      ))}
    </ol>
  )
}
