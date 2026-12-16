import { Badge } from '@/components/ui/badge'
import { statusLabel } from '@/utils/format'

const VARIANT = {
  SAVED: 'secondary',
  APPLIED: 'default',
  ASSESSMENT: 'warning',
  INTERVIEW: 'warning',
  SELECTED: 'success',
  REJECTED: 'danger',
  WITHDRAWN: 'secondary',
}

export default function StatusBadge({ status }) {
  return <Badge variant={VARIANT[status] ?? 'secondary'}>{statusLabel(status)}</Badge>
}
