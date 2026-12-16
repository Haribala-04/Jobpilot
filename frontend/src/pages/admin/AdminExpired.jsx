import { useState } from 'react'
import { Archive, RefreshCw, Trash2 } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Skeleton } from '@/components/ui/skeleton'
import { Table, TBody, TD, TH, THead, TR } from '@/components/ui/table'
import PageHeader from '@/components/common/PageHeader'
import EmptyState from '@/components/common/EmptyState'
import ErrorState from '@/components/common/ErrorState'
import ConfirmDialog from '@/components/common/ConfirmDialog'
import Pagination from '@/components/common/Pagination'
import VerificationBadge from '@/components/common/VerificationBadge'
import { useAsync } from '@/hooks/useAsync'
import { useToast } from '@/hooks/useToast'
import { deleteJob, listExpired, reverifyJob } from '@/services/adminService'
import { errorMessage } from '@/utils/errors'
import { formatDate } from '@/utils/format'

export default function AdminExpired() {
  const toast = useToast()
  const [page, setPage] = useState(0)
  const { data, loading, error, reload } = useAsync(() => listExpired({ page, size: 20 }), [page])
  const [busyId, setBusyId] = useState(null)
  const [toDelete, setToDelete] = useState(null)

  const reverify = async (job) => {
    setBusyId(job.id)
    try {
      const updated = await reverifyJob(job.id)
      toast.success(updated.status === 'ACTIVE' ? 'Job is active again' : 'Checked: job is still not available')
      reload()
    } catch (err) {
      toast.error(errorMessage(err))
    } finally {
      setBusyId(null)
    }
  }

  const remove = async () => {
    setBusyId(toDelete.id)
    try {
      await deleteJob(toDelete.id)
      toast.success('Job deleted')
      setToDelete(null)
      reload()
    } catch (err) {
      toast.error(errorMessage(err))
    } finally {
      setBusyId(null)
    }
  }

  return (
    <div>
      <PageHeader title="Expired jobs" description="Jobs that expired or could not be found at their source." />
      {error ? <ErrorState message={error} onRetry={reload} /> : loading && !data ? <Skeleton className="h-64 w-full" /> : data.content.length === 0 ? (
        <EmptyState icon={Archive} title="No expired jobs" description="Periodic re-verification moves closed postings here." />
      ) : (
        <>
          <Table>
            <THead><tr><TH>Job</TH><TH>Status</TH><TH>Last verified</TH><TH>Source</TH><TH><span className="sr-only">Actions</span></TH></tr></THead>
            <TBody>
              {data.content.map((j) => (
                <TR key={j.id}>
                  <TD><p className="font-semibold">{j.title}</p><p className="text-xs text-muted-foreground">{j.companyName}</p></TD>
                  <TD><VerificationBadge status={j.verificationStatus} /></TD>
                  <TD>{formatDate(j.lastVerifiedAt)}</TD>
                  <TD>{j.sourceName}</TD>
                  <TD className="text-right">
                    <Button size="sm" variant="outline" onClick={() => reverify(j)} disabled={busyId === j.id}><RefreshCw aria-hidden="true" /> Re-verify</Button>{' '}
                    <Button size="icon-sm" variant="ghost" onClick={() => setToDelete(j)} aria-label={`Delete ${j.title}`}><Trash2 /></Button>
                  </TD>
                </TR>
              ))}
            </TBody>
          </Table>
          <Pagination page={data.page} totalPages={data.totalPages} totalElements={data.totalElements} onPage={setPage} />
        </>
      )}
      <ConfirmDialog open={Boolean(toDelete)} onOpenChange={(o) => !o && setToDelete(null)} title="Delete this job?" description={toDelete ? `${toDelete.title} at ${toDelete.companyName} will be removed along with saved and tracked entries that point to it.` : ''} confirmLabel="Delete" destructive busy={busyId !== null} onConfirm={remove} />
    </div>
  )
}
