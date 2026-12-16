import { Compass } from 'lucide-react'
import { cn } from '@/utils/cn'

/**
 * The single place that renders the JobPilot mark.
 * To switch to a custom SVG later, replace <Compass /> below; nothing else in the app changes.
 * Light mode: white compass on brand blue. Dark mode: blue-ringed navy tile with a bright compass.
 */
const SIZES = {
  sm: { box: 'size-8 rounded-[9px]', icon: 'size-[18px]', text: 'text-lg' },
  md: { box: 'size-10 rounded-[11px]', icon: 'size-6', text: 'text-xl' },
  lg: { box: 'size-14 rounded-2xl', icon: 'size-8', text: 'text-2xl' },
  xl: { box: 'size-20 rounded-[22px]', icon: 'size-12', text: 'text-3xl' },
}

export function BrandMark({ size = 'md', className }) {
  const s = SIZES[size] ?? SIZES.md
  return (
    <span
      className={cn(
        'inline-flex shrink-0 items-center justify-center bg-[#2563EB] text-white shadow-sm',
        'dark:bg-[#0B1220] dark:text-[#60A5FA] dark:ring-1 dark:ring-[#2563EB]/70',
        s.box,
        className,
      )}
      aria-hidden="true"
    >
      <Compass className={s.icon} strokeWidth={2.1} />
    </span>
  )
}

export default function BrandLogo({ size = 'md', showWordmark = true, className, wordmarkClassName }) {
  const s = SIZES[size] ?? SIZES.md
  return (
    <span className={cn('inline-flex items-center gap-2.5', className)}>
      <BrandMark size={size} />
      {showWordmark ? (
        <span className={cn('font-display font-bold leading-none tracking-tight', s.text, wordmarkClassName)}>
          Job<span className="text-[#2563EB] dark:text-[#60A5FA]">Pilot</span>
        </span>
      ) : (
        <span className="sr-only">JobPilot</span>
      )}
    </span>
  )
}
