import { render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import VerificationBadge from './VerificationBadge'
import { VERIFICATION_META } from '@/utils/verification'
import { VERIFICATION_OPTIONS } from '@/utils/constants'

describe('VerificationBadge', () => {
  it.each(VERIFICATION_OPTIONS)('shows readable text for %s (not colour alone)', (status) => {
    render(<VerificationBadge status={status} />)
    expect(screen.getByText(VERIFICATION_META[status].label)).toBeInTheDocument()
  })

  it('has metadata for every status the API can return', () => {
    expect(Object.keys(VERIFICATION_META).sort()).toEqual([...VERIFICATION_OPTIONS].sort())
  })

  it('falls back to Unverified for an unknown status', () => {
    render(<VerificationBadge status="SOMETHING_NEW" />)
    expect(screen.getByText('Unverified')).toBeInTheDocument()
  })
})
