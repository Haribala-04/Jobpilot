export const MAX_RESUME_BYTES = 5 * 1024 * 1024
const ALLOWED_EXT = ['.pdf', '.docx']

/** Returns an error message for an unacceptable file, or null if it can be uploaded. */
export function validateResumeFile(file) {
  if (!file) return 'Choose a file to upload.'
  const name = file.name.toLowerCase()
  if (!ALLOWED_EXT.some((e) => name.endsWith(e))) return 'Only PDF and DOCX files are supported.'
  if (file.size > MAX_RESUME_BYTES) return 'The file is larger than 5 MB.'
  if (file.size === 0) return 'The file is empty.'
  return null
}

