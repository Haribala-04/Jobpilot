export const APPLICATION_STATUSES = ['SAVED', 'APPLIED', 'ASSESSMENT', 'INTERVIEW', 'SELECTED', 'REJECTED', 'WITHDRAWN']

export const APPLICATION_STATUS_LABELS = {
  SAVED: 'Saved',
  APPLIED: 'Applied',
  ASSESSMENT: 'Assessment',
  INTERVIEW: 'Interview',
  SELECTED: 'Selected',
  REJECTED: 'Rejected',
  WITHDRAWN: 'Withdrawn',
}

export const WORK_MODES = [
  { value: 'REMOTE', label: 'Remote' },
  { value: 'HYBRID', label: 'Hybrid' },
  { value: 'ONSITE', label: 'On-site' },
]

export const PROFILE_WORK_MODES = [{ value: 'ANY', label: 'Any' }, ...WORK_MODES]

export const EXPERIENCE_LEVELS = [
  { value: 'FRESHER', label: 'Fresher (0 years)' },
  { value: 'JUNIOR', label: 'Junior (1-2 years)' },
  { value: 'MID', label: 'Mid-level (3-5 years)' },
  { value: 'SENIOR', label: 'Senior (6+ years)' },
]

export const ATS_TYPES = [
  { value: 'GREENHOUSE', label: 'Greenhouse' },
  { value: 'LEVER', label: 'Lever' },
  { value: 'ASHBY', label: 'Ashby' },
  { value: 'OTHER', label: 'Other' },
]

export const VERIFICATION_OPTIONS = [
  'VERIFIED_OFFICIAL',
  'VERIFIED_ATS',
  'THIRD_PARTY',
  'UNVERIFIED',
  'EXPIRED',
  'UNAVAILABLE',
  'VERIFICATION_FAILED',
]

export const SORT_OPTIONS = [
  { value: 'newest', label: 'Newest first' },
  { value: 'match', label: 'Best match' },
  { value: 'oldest', label: 'Oldest first' },
  { value: 'title', label: 'Title A-Z' },
]

export const POSTED_WITHIN_OPTIONS = [
  { value: '1', label: 'Last 24 hours' },
  { value: '7', label: 'Last 7 days' },
  { value: '30', label: 'Last 30 days' },
  { value: '90', label: 'Last 90 days' },
]

export const MATCH_OPTIONS = [
  { value: '40', label: '40% or higher' },
  { value: '60', label: '60% or higher' },
  { value: '75', label: '75% or higher' },
  { value: '90', label: '90% or higher' },
]

export const TOKEN_KEY = 'jobpilot-token'
export const USER_KEY = 'jobpilot-user'
export const THEME_KEY = 'jobpilot-theme'

export const FILTER_KEYS = [
  'q', 'company', 'skills', 'location', 'exp', 'gradYear', 'type', 'mode',
  'salaryMin', 'salaryMax', 'minMatch', 'postedWithin', 'verification',
]
