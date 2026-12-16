import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import { describe, expect, it, vi } from 'vitest'
import JobCard from './JobCard'

const job = {
  id: 7,
  title: 'Test Engineer',
  companyName: 'Fixture Co',
  location: 'Testville',
  workMode: 'HYBRID',
  experienceMinYears: 0,
  experienceMaxYears: 2,
  requiredSkills: ['Java', 'SQL'],
  preferredSkills: [],
  postedAt: '2026-01-05T00:00:00Z',
  sourceName: 'Greenhouse',
  sourceOfficial: true,
  verificationStatus: 'VERIFIED_ATS',
  lastVerifiedAt: '2026-01-06T00:00:00Z',
  applicationUrl: 'https://example.test/apply/7',
  status: 'ACTIVE',
  matchPercent: 82,
  eligibility: 'ELIGIBLE',
  saved: false,
}

const renderCard = (props = {}) =>
  render(
    <MemoryRouter>
      <JobCard job={job} {...props} />
    </MemoryRouter>,
  )

describe('JobCard', () => {
  it('shows the fields required by the brief', () => {
    renderCard()
    expect(screen.getByRole('link', { name: 'Test Engineer' })).toHaveAttribute('href', '/app/jobs/7')
    expect(screen.getByText('Fixture Co')).toBeInTheDocument()
    expect(screen.getByText('Testville')).toBeInTheDocument()
    expect(screen.getByText('Hybrid')).toBeInTheDocument()
    expect(screen.getByText('0-2 years')).toBeInTheDocument()
    expect(screen.getByText('Java')).toBeInTheDocument()
    expect(screen.getByText('Verified ATS')).toBeInTheDocument()
    expect(screen.getByText(/official source/)).toBeInTheDocument()
    expect(screen.getByText(/Last verified/)).toBeInTheDocument()
    expect(screen.getByRole('img', { name: /Match: 82 percent/ })).toBeInTheDocument()
  })

  it('opens the original posting safely in a new tab', () => {
    renderCard()
    const apply = screen.getByRole('link', { name: /Apply/ })
    expect(apply).toHaveAttribute('href', 'https://example.test/apply/7')
    expect(apply).toHaveAttribute('target', '_blank')
    expect(apply).toHaveAttribute('rel', expect.stringContaining('noopener'))
  })

  it('calls save and compare handlers', async () => {
    const onToggleSave = vi.fn()
    const onToggleCompare = vi.fn()
    renderCard({ onToggleSave, onToggleCompare })
    await userEvent.click(screen.getByRole('button', { name: /Save Test Engineer/ }))
    await userEvent.click(screen.getByRole('checkbox', { name: /Compare/ }))
    expect(onToggleSave).toHaveBeenCalledWith(job)
    expect(onToggleCompare).toHaveBeenCalledWith(7)
  })

  it('flags ineligible and unavailable jobs', () => {
    renderCard({ job: { ...job, eligibility: 'NOT_ELIGIBLE', status: 'EXPIRED' } })
    expect(screen.getByText(/does not meet a mandatory requirement/i)).toBeInTheDocument()
    expect(screen.getByText(/Posting expired/)).toBeInTheDocument()
  })

  it('labels unlabelled sources as not official', () => {
    renderCard({ job: { ...job, sourceOfficial: false, verificationStatus: 'THIRD_PARTY' } })
    expect(screen.getByText(/not an official source/)).toBeInTheDocument()
  })
})
