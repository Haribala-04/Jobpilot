import { useState } from 'react'
import { Link } from 'react-router-dom'
import { Bell, BellRing, CheckCheck } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Card } from '@/components/ui/card'
import { Segmented } from '@/components/ui/tabs'
import { Skeleton } from '@/components/ui/skeleton'
import PageHeader from '@/components/common/PageHeader'
import EmptyState from '@/components/common/EmptyState'
import ErrorState from '@/components/common/ErrorState'
import { useAsync } from '@/hooks/useAsync'
import { useToast } from '@/hooks/useToast'
import { listNotifications, markAllNotificationsRead, markNotificationRead } from '@/services/notificationService'
import { errorMessage } from '@/utils/errors'
import { formatRelative, titleCase } from '@/utils/format'
import { cn } from '@/utils/cn'

export default function Notifications() {
  const toast = useToast()
  const [filter, setFilter] = useState('all')
  const { data, loading, error, reload, setData } = useAsync(() => listNotifications(filter === 'unread'), [filter])

  const read = async (n) => {
    if (n.read) return
    try {
      await markNotificationRead(n.id)
      setData((list) => list.map((x) => (x.id === n.id ? { ...x, read: true } : x)))
    } catch (err) {
      toast.error(errorMessage(err))
    }
  }
  const readAll = async () => {
    try {
      await markAllNotificationsRead()
      setData((list) => list.map((x) => ({ ...x, read: true })))
      toast.success('All notifications marked as read')
    } catch (err) {
      toast.error(errorMessage(err))
    }
  }

  const hasUnread = data?.some((n) => !n.read)

  return (
    <div>
      <PageHeader
        title="Notifications"
        description="New jobs from companies you watch, strong matches, and reminders you set."
        actions={
          <>
            <Segmented ariaLabel="Filter" value={filter} onChange={setFilter} options={[{ value: 'all', label: 'All' }, { value: 'unread', label: 'Unread' }]} />
            <Button variant="outline" onClick={readAll} disabled={!hasUnread}><CheckCheck aria-hidden="true" /> Mark all read</Button>
          </>
        }
      />
      {error ? (
        <ErrorState message={error} onRetry={reload} />
      ) : loading ? (
        <Skeleton className="h-64 w-full" />
      ) : data.length === 0 ? (
        <EmptyState icon={Bell} title={filter === 'unread' ? 'No unread notifications' : 'No notifications yet'} description="When something needs your attention it will show up here." />
      ) : (
        <ul className="space-y-2.5">
          {data.map((n) => (
            <li key={n.id}>
              <Card className={cn('flex items-start gap-3 p-4', !n.read && 'border-primary/40 bg-accent/40')}>
                <span className="mt-0.5 flex size-9 shrink-0 items-center justify-center rounded-full bg-accent text-accent-foreground"><BellRing className="size-4" aria-hidden="true" /></span>
                <div className="min-w-0 flex-1">
                  <p className={cn('text-sm', !n.read && 'font-semibold')}>{n.title}</p>
                  <p className="text-sm text-muted-foreground">{n.message}</p>
                  <p className="mt-1 text-xs text-muted-foreground">{titleCase(n.type)} &middot; {formatRelative(n.createdAt)}</p>
                </div>
                <div className="flex shrink-0 flex-col items-end gap-1.5">
                  {n.link?.startsWith('/') && (
                    <Link to={n.link} onClick={() => read(n)} className="text-sm font-semibold text-primary hover:underline">Open</Link>
                  )}
                  {!n.read && <button type="button" onClick={() => read(n)} className="text-xs font-medium text-muted-foreground hover:text-foreground">Mark read</button>}
                </div>
              </Card>
            </li>
          ))}
        </ul>
      )}
    </div>
  )
}
