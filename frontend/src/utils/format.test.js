import { describe, expect, it } from 'vitest'
import { experienceLabel, formatRelative, formatSalary, fromLocalInput, matchColor, matchTone, splitLines, titleCase, toLocalInput } from './format'
import { parseError } from './errors'

describe('matchTone / matchColor', () => {
  it('buckets percentages', () => {
    expect(matchTone(90)).toBe('strong')
    expect(matchTone(75)).toBe('strong')
    expect(matchTone(60)).toBe('good')
    expect(matchTone(40)).toBe('fair')
    expect(matchTone(10)).toBe('low')
    expect(matchTone(null)).toBe('none')
  })
  it('maps tones to theme variables, never a hard-coded colour', () => {
    expect(matchColor(80)).toBe('var(--success)')
    expect(matchColor(5)).toBe('var(--danger)')
    expect(matchColor(undefined)).toBe('var(--muted-foreground)')
  })
})

describe('formatters', () => {
  it('describes experience ranges', () => {
    expect(experienceLabel(null, null)).toBe('Experience not stated')
    expect(experienceLabel(0, 0)).toBe('Freshers welcome')
    expect(experienceLabel(2, 4)).toBe('2-4 years')
    expect(experienceLabel(3, null)).toBe('3+ years')
  })
  it('formats salary only when published', () => {
    expect(formatSalary(null, null, 'INR')).toBeNull()
    expect(formatSalary(100000, 200000, 'INR')).toContain('1,00,000')
  })
  it('formats relative time', () => {
    const now = new Date('2026-01-10T12:00:00Z').getTime()
    expect(formatRelative('2026-01-10T11:59:40Z', now)).toBe('just now')
    expect(formatRelative('2026-01-10T09:00:00Z', now)).toBe('3 h ago')
    expect(formatRelative('2026-01-08T12:00:00Z', now)).toBe('2 d ago')
  })
  it('round-trips datetime-local values', () => {
    const iso = '2026-03-04T09:30:00.000Z'
    expect(fromLocalInput(toLocalInput(iso))).toBe(iso)
    expect(fromLocalInput('')).toBeNull()
  })
  it('splits textarea lines and title-cases enums', () => {
    expect(splitLines(' a \n\n b ')).toEqual(['a', 'b'])
    expect(titleCase('VERIFIED_ATS')).toBe('Verified Ats')
  })
})

describe('parseError', () => {
  it('reads the API error shape', () => {
    const e = { response: { data: { message: 'Bad', fieldErrors: { email: 'Invalid' } } } }
    expect(parseError(e)).toEqual({ message: 'Bad', fieldErrors: { email: 'Invalid' } })
  })
  it('explains network failures', () => {
    expect(parseError({}).message).toMatch(/cannot reach the server/i)
  })
})
