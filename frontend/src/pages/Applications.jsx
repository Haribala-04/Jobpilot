import { useState } from 'react'
import { Link } from 'react-router-dom'
import { Calendar, Kanban, List } from 'lucide-react'
import { buttonVariants } from '@/components/ui/button'
import { Select } from '@/components/ui/select'
import { Segmented } from '@/components/ui/tabs'
import { Table, TBody, TD, TH, THead, TR } from '@/components/ui/table'
import PageHeader from '@/components/common/PageHeader'
import EmptyState from '@/components/common/EmptyState'
import ErrorState from '@/components/common/ErrorState'
import { Skeleton } from '@/components/ui/skeleton'
import StatusBadge from '@/components/applications/StatusBadge'
import ApplicationDialog from '@/components/applications/ApplicationDialog'
import { useAsync } from '@/hooks/useAsync'
import { useToast } from '@/hooks/useToast'
import { listApplications, updateApplication } from '@/services/applicationService'
import { APPLICATION_STATUSES } from '@/utils/constants'
import { errorMessage } from '@/utils/errors'
import { formatDate, formatDateTime, statusLabel } from '@/utils/format'

function AppCard({ app, onOpen, onStatus }) {
  return (
    <div className="rounded-xl border bg-card p-3 shadow-sm">
      <button type="button" onClick={() => onOpen(app)} className="block w-full text-left">
        <p className="font-semibold leading-snug hover:text-primary">{app.jobTitle}</p>
        <p className="text-[13px] text-muted-foreground">{app.companyName}</p>
      </button>
      <div className="mt-2 space-y-1 text-xs text-muted-foreground">
        {app.appliedOn && <p>Applied {formatDate(app.appliedOn)}</p>}
        {app.interviewAt && (
          <p className="flex items-center gap-1 font-medium text-warning">
            <Calendar className="size-3.5" aria-hidden="true" /> Interview {formatDateTime(app.interviewAt)}
          </p>
        )}
      </div>
      <Select className="mt-3 h-8 text-[13px]" value={app.status} onChange={(e) => onStatus(app, e.target.value)} aria-label={`Status for ${app.jobTitle}`}>
        {APPLICATION_STATUSES.map((s) => (
          <option key={s} value={s}>
            {statusLabel(s)}
          </option>
        ))}
      </Select>
    </div>
  )
}

export default function Applications() {
  const toast = useToast()
  const { data, loading, error, reload, setData } = useAsync(() => listApplications(), [])
  const [view, setView] = useState('board')
  const [selected, setSelected] = useState(null)

  const changeStatus = async (app, status) => {
    if (status === app.status) return
    try {
      const saved = await updateApplication(app.id, { status, appliedOn: app.appliedOn, notes: app.notes, interviewAt: app.interviewAt, reminderAt: app.reminderAt })
      setData((list) => list.map((a) => (a.id === app.id ? saved : a)))
      toast.success(`Moved to ${statusLabel(status)}`)
    } catch (err) {
      toast.error(errorMessage(err))
    }
  }

  const onSaved = (saved) => setData((list) => list.map((a) => (a.id === saved.id ? saved : a)))
  const onDeleted = (app) => setData((list) => list.filter((a) => a.id !== app.id))

  return (
    <div>
      <PageHeader
        title="Applications"
        description="Track where each application stands. Statuses are set by you; JobPilot cannot see decisions made by employers."
        actions={
          <Segmented
            ariaLabel="View"
            value={view}
            onChange={setView}
            options={[
              { value: 'board', label: 'Board', icon: Kanban },
              { value: 'list', label: 'List', icon: List },
            ]}
          />
        }
      />
      {error ? (
        <ErrorState message={error} onRetry={reload} />
      ) : loading ? (
        <Skeleton className="h-72 w-full" />
      ) : data.length === 0 ? (
        <EmptyState
          icon={Kanban}
          title="No applications tracked yet"
          description="Open a job and choose Track application to start following its progress."
          action={<Link to="/app/jobs" className={buttonVariants()}>Browse jobs</Link>}
        />
      ) : view === 'board' ? (
        <div className="flex gap-4 overflow-x-auto pb-4">
          {APPLICATION_STATUSES.map((s) => {
            const items = data.filter((a) => a.status === s)
            return (
              <section key={s} aria-label={`${statusLabel(s)} applications`} className="w-64 shrink-0 rounded-[14px] bg-muted/70 p-3">
                <h3 className="mb-3 flex items-center justify-between px-1 text-sm font-semibold">
                  {statusLabel(s)}
                  <span className="rounded-full bg-card px-2 py-0.5 text-xs text-muted-foreground">{items.length}</span>
                </h3>
                <div className="space-y-2.5">
                  {items.map((a) => (
                    <AppCard key={a.id} app={a} onOpen={setSelected} onStatus={changeStatus} />
                  ))}
                  {items.length === 0 && <p className="px-1 py-4 text-center text-xs text-muted-foreground">Nothing here</p>}
                </div>
              </section>
            )
          })}
        </div>
      ) : (
        <Table>
          <THead>
            <tr>
              <TH>Job</TH>
              <TH>Status</TH>
              <TH>Applied</TH>
              <TH>Interview</TH>
              <TH>Reminder</TH>
              <TH><span className="sr-only">Actions</span></TH>
            </tr>
          </THead>
          <TBody>
            {data.map((a) => (
              <TR key={a.id}>
                <TD>
                  <p className="font-semibold">{a.jobTitle}</p>
                  <p className="text-xs text-muted-foreground">{a.companyName}</p>
                </TD>
                <TD><StatusBadge status={a.status} /></TD>
                <TD>{formatDate(a.appliedOn)}</TD>
                <TD>{formatDateTime(a.interviewAt)}</TD>
                <TD>{formatDateTime(a.reminderAt)}</TD>
                <TD className="text-right">
                  <button type="button" onClick={() => setSelected(a)} className="text-sm font-semibold text-primary hover:underline">
                    Edit
                  </button>
                </TD>
              </TR>
            ))}
          </TBody>
        </Table>
      )}

      <ApplicationDialog
        open={Boolean(selected)}
        onOpenChange={(o) => !o && setSelected(null)}
        application={selected}
        onSaved={onSaved}
        onDeleted={onDeleted}
      />
    </div>
  )
}
