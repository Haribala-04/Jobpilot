import { cn } from '@/utils/cn'

export function Card({ className, ...props }) {
  return <div className={cn('rounded-[14px] border bg-card text-card-foreground', className)} {...props} />
}
export function CardHeader({ className, ...props }) {
  return <div className={cn('flex flex-col gap-1 p-5 pb-3', className)} {...props} />
}
export function CardTitle({ className, as: Tag = 'h3', ...props }) {
  return <Tag className={cn('font-display text-base font-semibold leading-snug', className)} {...props} />
}
export function CardDescription({ className, ...props }) {
  return <p className={cn('text-sm text-muted-foreground', className)} {...props} />
}
export function CardContent({ className, ...props }) {
  return <div className={cn('p-5 pt-2', className)} {...props} />
}
export function CardFooter({ className, ...props }) {
  return <div className={cn('flex items-center gap-2 border-t p-4', className)} {...props} />
}
