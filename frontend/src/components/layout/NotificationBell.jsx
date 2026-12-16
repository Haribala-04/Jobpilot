import { useCallback, useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { Bell } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { DropdownMenu, DropdownMenuContent, DropdownMenuItem, DropdownMenuLabel, DropdownMenuSeparator, DropdownMenuTrigger } from '@/components/ui/dropdown-menu'
import { formatRelative } from '@/utils/format'
import { cn } from '@/utils/cn'
import * as notificationService from '@/services/notificationService'

export default function NotificationBell() {
  const navigate = useNavigate()
  const [count, setCount] = useState(0)
  const [items, setItems] = useState([])
  const [loaded, setLoaded] = useState(false)

  const refreshCount = useCallback(() => {
    notificationService.getUnreadCount().then((r) => setCount(r.count)).catch(() => {})
  }, [])

  useEffect(() => {
    refreshCount()
    const t = setInterval(refreshCount, 60000)
    return () => clearInterval(t)
  }, [refreshCount])

  const onOpenChange = (open) => {
    if (!open) return
    notificationService
      .listNotifications(false)
      .then((list) => setItems(list.slice(0, 6)))
      .catch(() => setItems([]))
      .finally(() => setLoaded(true))
  }

  const open = async (n) => {
    if (!n.read) {
      await notificationService.markNotificationRead(n.id).catch(() => {})
      setItems((list) => list.map((x) => (x.id === n.id ? { ...x, read: true } : x)))
      setCount((c) => Math.max(0, c - 1))
    }
    if (n.link) navigate(n.link.startsWith('/') ? n.link : '/app/notifications')
  }

  const markAll = async () => {
    await notificationService.markAllNotificationsRead().catch(() => {})
    setItems((list) => list.map((x) => ({ ...x, read: true })))
    setCount(0)
  }

  return (
    <DropdownMenu onOpenChange={onOpenChange}>
      <DropdownMenuTrigger asChild>
        <Button variant="ghost" size="icon" className="relative" aria-label={count ? `Notifications, ${count} unread` : 'Notifications'}>
          <Bell className="size-[18px]" aria-hidden="true" />
          {count > 0 && (
            <span className="absolute right-1.5 top-1.5 flex min-w-4 items-center justify-center rounded-full bg-danger px-1 text-[10px] font-bold leading-4 text-white dark:text-[#08101f]">
              {count > 9 ? '9+' : count}
            </span>
          )}
        </Button>
      </DropdownMenuTrigger>
      <DropdownMenuContent className="w-80">
        <div className="flex items-center justify-between pr-1">
          <DropdownMenuLabel>Notifications</DropdownMenuLabel>
          {count > 0 && (
            <button type="button" onClick={markAll} className="rounded px-1.5 py-1 text-xs font-semibold text-primary hover:underline">
              Mark all read
            </button>
          )}
        </div>
        <DropdownMenuSeparator />
        {loaded && items.length === 0 && <p className="px-2.5 py-6 text-center text-sm text-muted-foreground">You are all caught up.</p>}
        {items.map((n) => (
          <DropdownMenuItem key={n.id} onSelect={() => open(n)} className="flex-col items-start gap-0.5">
            <span className={cn('text-sm', !n.read && 'font-semibold')}>
              {!n.read && <span className="mr-1.5 inline-block size-2 rounded-full bg-primary" aria-label="Unread" />}
              {n.title}
            </span>
            <span className="line-clamp-2 text-xs text-muted-foreground">{n.message}</span>
            <span className="text-[11px] text-muted-foreground">{formatRelative(n.createdAt)}</span>
          </DropdownMenuItem>
        ))}
        <DropdownMenuSeparator />
        <DropdownMenuItem asChild>
          <Link to="/app/notifications" className="justify-center font-semibold text-primary">
            View all notifications
          </Link>
        </DropdownMenuItem>
      </DropdownMenuContent>
    </DropdownMenu>
  )
}
