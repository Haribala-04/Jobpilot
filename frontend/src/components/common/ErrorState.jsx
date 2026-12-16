import { TriangleAlert } from 'lucide-react'
import { Button } from '@/components/ui/button'

export default function ErrorState({ message, onRetry }) {
  return (
    <div role="alert" className="flex flex-col items-center rounded-[14px] border border-danger/30 bg-danger-bg px-6 py-10 text-center">
      <TriangleAlert className="mb-3 size-8 text-danger" aria-hidden="true" />
      <h3 className="font-display text-lg font-semibold text-danger">Could not load this page</h3>
      <p className="mt-1 max-w-md text-sm text-foreground/80">{message}</p>
      {onRetry && (
        <Button variant="outline" className="mt-4" onClick={onRetry}>
          Try again
        </Button>
      )}
    </div>
  )
}
