import { useState } from 'react'
import { Badge } from '@/components/ui/badge'
import { Skeleton } from '@/components/ui/skeleton'
import { Table, TBody, TD, TH, THead, TR } from '@/components/ui/table'
import PageHeader from '@/components/common/PageHeader'
import ErrorState from '@/components/common/ErrorState'
import Pagination from '@/components/common/Pagination'
import { useAsync } from '@/hooks/useAsync'
import { listCollectionLogs } from '@/services/adminService'
import { formatDateTime } from '@/utils/format'

const TONE = { SUCCESS: 'success', PARTIAL: 'warning', FAILED: 'danger', RUNNING: 'default' }

export default function AdminCollectionLogs() {
  const [page, setPage] = useState(0)
  const { data, loading, error, reload } = useAsync(() => listCollectionLogs({ page, size: 20 }), [page])
  return (
    <div>
      <PageHeader title="Collection logs" description="Every job collection run, with what it found." />
      {error ? <ErrorState message={error} onRetry={reload} /> : loading && !data ? <Skeleton className="h-64 w-full" /> : (
        <>
          <Table>
            <THead><tr><TH>Source</TH><TH>Started</TH><TH>Finished</TH><TH>Status</TH><TH>Fetched</TH><TH>New</TH><TH>Updated</TH><TH>Duplicates</TH><TH>Error</TH></tr></THead>
            <TBody>
              {data.content.map((l) => (
                <TR key={l.id}>
                  <TD className="font-semibold">{l.sourceName}</TD>
                  <TD>{formatDateTime(l.startedAt)}</TD>
                  <TD>{formatDateTime(l.finishedAt)}</TD>
                  <TD><Badge variant={TONE[l.status] ?? 'secondary'}>{l.status}</Badge></TD>
                  <TD>{l.fetchedCount}</TD><TD>{l.insertedCount}</TD><TD>{l.updatedCount}</TD><TD>{l.duplicateCount}</TD>
                  <TD className="max-w-xs truncate text-xs text-muted-foreground" title={l.errorMessage ?? ''}>{l.errorMessage || '-'}</TD>
                </TR>
              ))}
              {data.content.length === 0 && <TR><TD colSpan={9} className="py-10 text-center text-muted-foreground">No collection has run yet. Run one from Sources.</TD></TR>}
            </TBody>
          </Table>
          <Pagination page={data.page} totalPages={data.totalPages} totalElements={data.totalElements} onPage={setPage} />
        </>
      )}
    </div>
  )
}
