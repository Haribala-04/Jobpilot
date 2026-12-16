import { useState } from 'react'
import { Link } from 'react-router-dom'
import { Skeleton } from '@/components/ui/skeleton'
import { Table, TBody, TD, TH, THead, TR } from '@/components/ui/table'
import PageHeader from '@/components/common/PageHeader'
import ErrorState from '@/components/common/ErrorState'
import Pagination from '@/components/common/Pagination'
import VerificationBadge from '@/components/common/VerificationBadge'
import { useAsync } from '@/hooks/useAsync'
import { listVerificationLogs } from '@/services/adminService'
import { formatDateTime } from '@/utils/format'

export default function AdminVerificationLogs() {
  const [page, setPage] = useState(0)
  const { data, loading, error, reload } = useAsync(() => listVerificationLogs({ page, size: 20 }), [page])
  return (
    <div>
      <PageHeader title="Verification logs" description="Each check of a job's source, link and availability." />
      {error ? <ErrorState message={error} onRetry={reload} /> : loading && !data ? <Skeleton className="h-64 w-full" /> : (
        <>
          <Table>
            <THead><tr><TH>Job</TH><TH>Checked</TH><TH>Result</TH><TH>HTTP</TH><TH>Redirects</TH><TH>Final URL</TH><TH>Detail</TH></tr></THead>
            <TBody>
              {data.content.map((l) => (
                <TR key={l.id}>
                  <TD><Link to={`/app/jobs/${l.jobId}`} className="font-semibold hover:text-primary">{l.jobTitle}</Link></TD>
                  <TD>{formatDateTime(l.checkedAt)}</TD>
                  <TD><VerificationBadge status={l.resultStatus} /></TD>
                  <TD>{l.httpStatus ?? '-'}</TD>
                  <TD>{l.redirectCount}</TD>
                  <TD className="max-w-48 truncate text-xs" title={l.finalUrl ?? ''}>{l.finalUrl || '-'}</TD>
                  <TD className="max-w-xs text-xs text-muted-foreground">{l.detail || '-'}</TD>
                </TR>
              ))}
              {data.content.length === 0 && <TR><TD colSpan={7} className="py-10 text-center text-muted-foreground">No verification checks recorded yet.</TD></TR>}
            </TBody>
          </Table>
          <Pagination page={data.page} totalPages={data.totalPages} totalElements={data.totalElements} onPage={setPage} />
        </>
      )}
    </div>
  )
}
