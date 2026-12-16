import { Link } from 'react-router-dom'
import { Compass } from 'lucide-react'
import { buttonVariants } from '@/components/ui/button'
import ThemeToggle from '@/components/theme/ThemeToggle'

export default function NotFound() {
  return (
    <main className="flex min-h-screen flex-col items-center justify-center gap-4 bg-background p-6 text-center">
      <div className="absolute right-4 top-4">
        <ThemeToggle />
      </div>
      <Compass className="size-16 text-primary" strokeWidth={1.4} aria-hidden="true" />
      <h1 className="text-4xl font-bold">Off the map</h1>
      <p className="max-w-sm text-muted-foreground">We could not find that page. It may have moved, or the address may be mistyped.</p>
      <Link to="/" className={buttonVariants({ size: 'lg' })}>
        Back to JobPilot
      </Link>
    </main>
  )
}
