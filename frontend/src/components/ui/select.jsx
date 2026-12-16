import { ChevronDown } from 'lucide-react'
import { cn } from '@/utils/cn'

/** Styled native <select>: keeps full keyboard/mobile accessibility. */
export function Select({ className, children, ...props }) {
  return (
    <div className="relative">
      <select
        className={cn(
          'h-10 w-full appearance-none rounded-[10px] border border-input bg-card pl-3 pr-9 text-sm text-foreground transition-colors focus-visible:border-primary disabled:cursor-not-allowed disabled:opacity-60',
          className,
        )}
        {...props}
      >
        {children}
      </select>
      <ChevronDown className="pointer-events-none absolute right-3 top-1/2 size-4 -translate-y-1/2 text-muted-foreground" aria-hidden="true" />
    </div>
  )
}
