import { Card } from '@/components/ui/card'
import { Skeleton } from '@/components/ui/skeleton'

export default function StatCard({ icon: Icon, label, value, loading, hint }) {
  return (
    <Card className="p-4">
      <div className="flex items-center gap-3">
        <span className="flex size-10 shrink-0 items-center justify-center rounded-xl bg-accent text-accent-foreground">
          <Icon className="size-5" aria-hidden="true" />
        </span>
        <div className="min-w-0">
          <p className="truncate text-[13px] font-medium text-muted-foreground">{label}</p>
          {loading ? <Skeleton className="mt-1 h-7 w-14" /> : <p className="font-display text-2xl font-bold leading-tight">{value ?? 0}</p>}
        </div>
      </div>
      {hint && <p className="mt-2 text-xs text-muted-foreground">{hint}</p>}
    </Card>
  )
}
