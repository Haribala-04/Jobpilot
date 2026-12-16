import { cn } from '@/utils/cn'

export function Table({ className, ...props }) {
  return (
    <div className="w-full overflow-x-auto rounded-[14px] border bg-card">
      <table className={cn('w-full text-left text-sm', className)} {...props} />
    </div>
  )
}
export function THead({ className, ...props }) {
  return <thead className={cn('border-b bg-muted/60 text-xs font-semibold text-muted-foreground', className)} {...props} />
}
export function TH({ className, ...props }) {
  return <th scope="col" className={cn('whitespace-nowrap px-4 py-3 font-semibold', className)} {...props} />
}
export function TBody({ className, ...props }) {
  return <tbody className={cn('divide-y', className)} {...props} />
}
export function TR({ className, ...props }) {
  return <tr className={cn('transition-colors hover:bg-muted/40', className)} {...props} />
}
export function TD({ className, ...props }) {
  return <td className={cn('px-4 py-3 align-middle', className)} {...props} />
}
