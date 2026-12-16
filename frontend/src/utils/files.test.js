import { describe, expect, it } from 'vitest'
import { validateResumeFile } from './files'

const file = (name, size = 1000) => ({ name, size })

describe('validateResumeFile', () => {
  it('accepts pdf and docx', () => {
    expect(validateResumeFile(file('cv.pdf'))).toBeNull()
    expect(validateResumeFile(file('CV.DOCX'))).toBeNull()
  })
  it('rejects other types, empty and oversize files', () => {
    expect(validateResumeFile(file('cv.exe'))).toMatch(/PDF and DOCX/)
    expect(validateResumeFile(file('cv.pdf', 5 * 1024 * 1024 + 1))).toMatch(/5 MB/)
    expect(validateResumeFile(file('cv.pdf', 0))).toMatch(/empty/)
    expect(validateResumeFile(undefined)).toMatch(/Choose/)
  })
})
