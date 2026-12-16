import { useState } from 'react'
import { Link } from 'react-router-dom'
import { Building2, Eye, Plus } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Card } from '@/components/ui/card'
import { Select } from '@/components/ui/select'
import { Skeleton } from '@/components/ui/skeleton'
import PageHeader from '@/components/common/PageHeader'
import EmptyState from '@/components/common/EmptyState'
import ErrorState from '@/components/common/ErrorState'
import { useAsync } from '@/hooks/useAsync'
import { useToast } from '@/hooks/useToast'
import { getCompanies } from '@/services/jobService'
import { addToWatchlist, getWatchlist, removeFromWatchlist } from '@/services/notificationService'
import { errorMessage } from '@/utils/errors'

export default function Watchlist() {
  const toast = useToast()
  const list = useAsync(getWatchlist, [])
  const companies = useAsync(() => getCompanies().catch(() => []), [])
  const [pick, setPick] = useState('')
  const [busy, setBusy] = useState(false)

  const watchedIds = new Set((list.data ?? []).map((w) => w.companyId))
  const available = (companies.data ?? []).filter((c) => !watchedIds.has(c.id))

  const add = async () => {
    if (!pick) return
    setBusy(true)
    try {
      await addToWatchlist(pick)
      toast.success('Company added to your watchlist')
      setPick('')
      await list.reload()
    } catch (err) {
      toast.error(errorMessage(err))
    } finally {
      setBusy(false)
    }
  }

  const remove = async (w) => {
    try {
      await removeFromWatchlist(w.companyId)
      list.setData((d) => d.filter((x) => x.companyId !== w.companyId))
      toast.success(`Stopped watching ${w.companyName}`)
    } catch (err) {
      toast.error(errorMessage(err))
    }
  }

  return (
    <div>
      <PageHeader title="Company watchlist" description="Get a notification when a company you follow publishes a new job." />
      <Card className="mb-6 p-4">
        <div className="flex flex-wrap items-end gap-3">
          <div className="min-w-56 flex-1">
            <label htmlFor="wl-company" className="mb-1.5 block text-sm font-medium">Add a company</label>
            <Select id="wl-company" value={pick} onChange={(e) => setPick(e.target.value)} disabled={!available.length}>
              <option value="">{available.length ? 'Select a company' : 'No more companies to add'}</option>
              {available.map((c) => <option key={c.id} value={c.id}>{c.name} ({c.openJobs} open)</option>)}
            </Select>
          </div>
          <Button onClick={add} disabled={!pick || busy}><Plus aria-hidden="true" /> Watch company</Button>
        </div>
      </Card>

      {list.error ? (
        <ErrorState message={list.error} onRetry={list.reload} />
      ) : list.loading ? (
        <Skeleton className="h-40 w-full" />
      ) : list.data.length === 0 ? (
        <EmptyState icon={Eye} title="You are not watching any companies" description="Companies appear here once an administrator has added them. You can also watch a company from any of its job pages." />
      ) : (
        <ul className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
          {list.data.map((w) => (
            <li key={w.companyId}>
              <Card className="flex h-full flex-col p-5">
                <div className="flex items-start gap-3">
                  <span className="flex size-10 items-center justify-center rounded-xl bg-accent text-accent-foreground"><Building2 className="size-5" aria-hidden="true" /></span>
                  <div className="min-w-0">
                    <h3 className="truncate font-display font-semibold">{w.companyName}</h3>
                    <p className="text-sm text-muted-foreground">{w.openJobs} open job{w.openJobs === 1 ? '' : 's'}</p>
                  </div>
                </div>
                <div className="mt-4 flex gap-2 pt-1">
                  <Link to={`/app/jobs?company=${encodeURIComponent(w.companyName)}`} className="inline-flex h-8 items-center rounded-[10px] bg-primary px-3 text-[13px] font-semibold text-primary-foreground hover:bg-primary-hover">View jobs</Link>
                  <Button size="sm" variant="outline" onClick={() => remove(w)}>Unwatch</Button>
                </div>
              </Card>
            </li>
          ))}
        </ul>
      )}
    </div>
  )
}
