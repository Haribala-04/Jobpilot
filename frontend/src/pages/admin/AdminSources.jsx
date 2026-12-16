import { useState } from 'react'
import { Play } from 'lucide-react'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import { Card } from '@/components/ui/card'
import { Skeleton } from '@/components/ui/skeleton'
import { Switch } from '@/components/ui/switch'
import PageHeader from '@/components/common/PageHeader'
import ErrorState from '@/components/common/ErrorState'
import { useAsync } from '@/hooks/useAsync'
import { useToast } from '@/hooks/useToast'
import { listSources, runSource, updateSource } from '@/services/adminService'
import { errorMessage } from '@/utils/errors'
import { formatDateTime } from '@/utils/format'

export default function AdminSources() {
  const toast = useToast()
  const { data, loading, error, reload, setData } = useAsync(listSources, [])
  const [running, setRunning] = useState(null)

  const toggle = async (s, enabled) => {
    try {
      const saved = await updateSource(s.id, { enabled })
      setData((list) => list.map((x) => (x.id === s.id ? saved : x)))
      toast.success(`${s.name} ${enabled ? 'enabled' : 'disabled'}`)
    } catch (err) {
      toast.error(errorMessage(err))
    }
  }

  const run = async (s) => {
    setRunning(s.id)
    try {
      const log = await runSource(s.id)
      const text = `${s.name}: ${log.fetchedCount} fetched, ${log.insertedCount} new, ${log.updatedCount} updated, ${log.duplicateCount} duplicates.`
      if (log.status === 'FAILED') toast.error(`${s.name} failed. ${log.errorMessage ?? ''}`)
      else toast.success(text)
      reload()
    } catch (err) {
      toast.error(errorMessage(err))
    } finally {
      setRunning(null)
    }
  }

  return (
    <div>
      <PageHeader title="Job sources" description="Official sources that jobs are collected from. Each run fetches every approved company that uses the source's ATS." />
      {error ? (
        <ErrorState message={error} onRetry={reload} />
      ) : loading ? (
        <Skeleton className="h-48 w-full" />
      ) : (
        <ul className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">
          {data.map((s) => (
            <li key={s.id}>
              <Card className="flex h-full flex-col p-5">
                <div className="flex items-start justify-between gap-3">
                  <div>
                    <h3 className="font-display text-lg font-semibold">{s.name}</h3>
                    <p className="text-sm text-muted-foreground">{s.type}</p>
                  </div>
                  <Badge variant={s.official ? 'success' : 'warning'}>{s.official ? 'Official' : 'Not official'}</Badge>
                </div>
                <p className="mt-3 break-all text-xs text-muted-foreground">{s.baseUrl}</p>
                <p className="mt-2 text-sm">Last run: {formatDateTime(s.lastRunAt)}</p>
                <div className="mt-auto flex items-center justify-between pt-5">
                  <label className="flex items-center gap-2 text-sm font-medium">
                    <Switch checked={s.enabled} onCheckedChange={(v) => toggle(s, v)} aria-label={`${s.name} enabled`} /> Enabled
                  </label>
                  <Button size="sm" onClick={() => run(s)} disabled={running !== null || !s.enabled}>
                    <Play aria-hidden="true" /> {running === s.id ? 'Running...' : 'Run now'}
                  </Button>
                </div>
              </Card>
            </li>
          ))}
        </ul>
      )}
    </div>
  )
}
