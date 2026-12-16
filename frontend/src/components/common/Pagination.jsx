import { ChevronLeft, ChevronRight } from 'lucide-react'
import { Button } from '@/components/ui/button'

export default function Pagination({ page, totalPages, totalElements, onPage }) {
  if (!totalPages || totalPages <= 1) {
    return totalElements != null ? <p className="py-2 text-sm text-muted-foreground">{totalElements} result{totalElements === 1 ? '' : 's'}</p> : null
  }
  return (
    <nav className="flex flex-wrap items-center justify-between gap-3 py-3" aria-label="Pagination">
      <p className="text-sm text-muted-foreground">
        Page {page + 1} of {totalPages}
        {totalElements != null && ` · ${totalElements} results`}
      </p>
      <div className="flex gap-2">
        <Button variant="outline" size="sm" disabled={page <= 0} onClick={() => onPage(page - 1)}>
          <ChevronLeft aria-hidden="true" /> Previous
        </Button>
        <Button variant="outline" size="sm" disabled={page >= totalPages - 1} onClick={() => onPage(page + 1)}>
          Next <ChevronRight aria-hidden="true" />
        </Button>
      </div>
    </nav>
  )
}
