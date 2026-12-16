import { useEffect, useState } from 'react'
import { NavLink, Outlet, useLocation } from 'react-router-dom'
import { Menu, X } from 'lucide-react'
import BrandLogo from '@/components/common/BrandLogo'
import ThemeToggle from '@/components/theme/ThemeToggle'
import NotificationBell from './NotificationBell'
import UserMenu from './UserMenu'
import { Button } from '@/components/ui/button'
import { cn } from '@/utils/cn'

function NavItems({ groups, onNavigate }) {
  return (
    <nav aria-label="Main" className="flex-1 space-y-6 overflow-y-auto px-3 py-4">
      {groups.map((g) => (
        <div key={g.label ?? 'main'}>
          {g.label && <p className="mb-1.5 px-3 text-xs font-semibold text-sidebar-foreground/60">{g.label}</p>}
          <ul className="space-y-0.5">
            {g.items.map(({ to, label, icon: Icon, end }) => (
              <li key={to}>
                <NavLink
                  to={to}
                  end={end}
                  onClick={onNavigate}
                  className={({ isActive }) =>
                    cn(
                      'flex items-center gap-3 rounded-[10px] px-3 py-2.5 text-sm font-medium text-sidebar-foreground transition-colors hover:bg-sidebar-accent hover:text-white',
                      isActive && 'bg-sidebar-accent text-white shadow-[inset_3px_0_0_#3b82f6]',
                    )
                  }
                >
                  <Icon className="size-[18px] shrink-0" aria-hidden="true" />
                  {label}
                </NavLink>
              </li>
            ))}
          </ul>
        </div>
      ))}
    </nav>
  )
}

/**
 * Shared app shell: dark sidebar (off-canvas on mobile) + header with notifications, theme and account menu.
 * `titles` maps a pathname to the page title shown in the header.
 */
export default function Shell({ groups, areaLabel, titles }) {
  const [open, setOpen] = useState(false)
  const { pathname } = useLocation()

  useEffect(() => {
    setOpen(false)
  }, [pathname])
  useEffect(() => {
    if (!open) return undefined
    const onKey = (e) => e.key === 'Escape' && setOpen(false)
    document.addEventListener('keydown', onKey)
    return () => document.removeEventListener('keydown', onKey)
  }, [open])

  const title =
    titles[pathname] ?? Object.entries(titles).find(([p]) => pathname.startsWith(`${p}/`))?.[1] ?? areaLabel

  const sidebar = (
    <div className="flex h-full w-64 flex-col bg-sidebar text-sidebar-foreground">
      <div className="flex h-16 items-center justify-between border-b border-sidebar-border px-5">
        <BrandLogo size="sm" wordmarkClassName="text-white" />
        <button
          type="button"
          className="rounded-md p-1.5 text-sidebar-foreground hover:bg-sidebar-accent lg:hidden"
          onClick={() => setOpen(false)}
          aria-label="Close menu"
        >
          <X className="size-5" />
        </button>
      </div>
      <NavItems groups={groups} onNavigate={() => setOpen(false)} />
      <p className="border-t border-sidebar-border px-5 py-3 text-xs text-sidebar-foreground/60">{areaLabel}</p>
    </div>
  )

  return (
    <div className="min-h-screen bg-background">
      <a href="#main" className="sr-only z-[200] rounded bg-primary px-3 py-2 text-primary-foreground focus:not-sr-only focus:fixed focus:left-3 focus:top-3">
        Skip to content
      </a>
      <aside className="fixed inset-y-0 left-0 z-30 hidden lg:block">{sidebar}</aside>

      {open && (
        <div className="fixed inset-0 z-40 lg:hidden">
          <div className="absolute inset-0 bg-black/55" onClick={() => setOpen(false)} aria-hidden="true" />
          <div className="relative h-full w-64 animate-[pop-in_0.18s_ease-out]">{sidebar}</div>
        </div>
      )}

      <div className="lg:pl-64">
        <header className="sticky top-0 z-20 flex h-16 items-center gap-2 border-b bg-background/85 px-4 backdrop-blur sm:px-6">
          <Button variant="ghost" size="icon" className="lg:hidden" onClick={() => setOpen(true)} aria-label="Open menu" aria-expanded={open}>
            <Menu className="size-5" />
          </Button>
          <h2 className="font-display text-lg font-semibold">{title}</h2>
          <div className="ml-auto flex items-center gap-1.5">
            <NotificationBell />
            <ThemeToggle />
            <UserMenu />
          </div>
        </header>
        <main id="main" className="mx-auto w-full max-w-7xl px-4 py-6 sm:px-6 sm:py-8">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
