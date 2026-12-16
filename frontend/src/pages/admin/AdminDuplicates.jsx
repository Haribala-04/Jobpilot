import { useState } from 'react'
import { Copy } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Card } from '@/components/ui/card'
import { Skeleton } from '@/components/ui/skeleton'
import PageHeader from '@/components/common/PageHeader'
import EmptyState from '@/components/common/EmptyState'
import ErrorState from '@/components/common/ErrorState'
import { useAsync } from '@/hooks/useAsync'
import { useToast } from '@/hooks/useToast'
import { listDuplicates, mergeDuplicates } from '@/services/adminService'
import { errorMessage } from '@/utils/errors'
import { formatDate } from '@/utils/format'

function Group({ group, onMerged }) {
  const toast = useToast()
  const [keep, setKeep] = useState(group.jobs[0].id)
  const [busy, setBusy] = useState(false)

  const merge = async () => {
    setBusy(true)
    try {
      await mergeDuplicates({ keepJobId: keep, duplicateIds: group.jobs.filter((j) => j.id !== keep).map((j) => j.id) })
      toast.success('Duplicates merged')
      onMerged()
    } catch (err) {
      toast.error(errorMessage(err))
    } finally {
      setBusy(false)
    }
  }

  return (
    <Card className="p-5">
      <fieldset>
        <legend className="mb-3 font-display font-semibold">{group.jobs[0].title} at {group.jobs[0].companyName}</legend>
        <div className="space-y-2">
          {group.jobs.map((j) => (
            <label key={j.id} className="flex cursor-pointer items-start gap-3 rounded-lg border p-3 has-[:checked]:border-primary has-[:checked]:bg-accent/50">
              <input type="radio" name={`keep-${group.fingerprint}`} className="mt-1 accent-[var(--primary)]" checked={keep === j.id} onChange={() => setKeep(j.id)} />
              <span className="text-sm">
                <span className="font-medium">Job #{j.id}</span> &middot; {j.sourceName} &middot; {j.location || 'No location'} &middot; posted {formatDate(j.postedAt)}
                <span className="block text-xs text-muted-foreground">{j.applicationUrl}</span>
              </span>
            </label>
          ))}
        </div>
      </fieldset>
      <div className="mt-4 flex items-center justify-between gap-3">
        <p className="text-xs text-muted-foreground">The selected job is kept. The others are marked as duplicates and hidden from seekers.</p>
        <Button size="sm" onClick={merge} disabled={busy}>{busy ? 'Merging...' : 'Keep selected, merge rest'}</Button>
      </div>
    </Card>
  )
}

export default function AdminDuplicates() {
  const { data, loading, error, reload } = useAsync(listDuplicates, [])
  return (
    <div>
      <PageHeader title="Duplicate jobs" description="Jobs that share the same company, title and location." />
      {error ? <ErrorState message={error} onRetry={reload} /> : loading ? <Skeleton className="h-48 w-full" /> : data.length === 0 ? (
        <EmptyState icon={Copy} title="No duplicates found" description="Jobs are de-duplicated during collection. Anything that slips through will appear here." />
      ) : (
        <div className="space-y-4">{data.map((g) => <Group key={g.fingerprint} group={g} onMerged={reload} />)}</div>
      )}
    </div>
  )
}
