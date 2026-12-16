import { BadgeCheck, CircleHelp, Clock, ShieldAlert, ShieldCheck, TriangleAlert, CircleX } from 'lucide-react'

export const VERIFICATION_META = {
  VERIFIED_OFFICIAL: { label: 'Verified official', variant: 'success', icon: ShieldCheck, hint: 'Apply link is on the company’s own career domain.' },
  VERIFIED_ATS: { label: 'Verified ATS', variant: 'success', icon: BadgeCheck, hint: 'Posted on a supported applicant tracking system.' },
  THIRD_PARTY: { label: 'Third-party', variant: 'warning', icon: TriangleAlert, hint: 'Not an official company source. Check the company site before applying.' },
  UNVERIFIED: { label: 'Unverified', variant: 'secondary', icon: CircleHelp, hint: 'Source has not been verified yet.' },
  EXPIRED: { label: 'Expired', variant: 'danger', icon: Clock, hint: 'This posting has expired.' },
  UNAVAILABLE: { label: 'Unavailable', variant: 'danger', icon: CircleX, hint: 'The posting could not be found at its source.' },
  VERIFICATION_FAILED: { label: 'Verification failed', variant: 'danger', icon: ShieldAlert, hint: 'The last verification attempt failed.' },
}
