import { Badge } from '@/components/ui/badge'
import { VERIFICATION_META } from '@/utils/verification'


export default function VerificationBadge({ status, className }) {
  const meta = VERIFICATION_META[status] ?? VERIFICATION_META.UNVERIFIED
  const Icon = meta.icon
  return (
    <Badge variant={meta.variant} className={className} title={meta.hint}>
      <Icon aria-hidden="true" />
      {meta.label}
    </Badge>
  )
}
