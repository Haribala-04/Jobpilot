import { useCallback, useState } from 'react'
import { saveJob, unsaveJob } from '@/services/jobService'
import { useToast } from './useToast'
import { errorMessage } from '@/utils/errors'

/** Toggle the saved state of a job; `onChange(jobId, saved)` lets the page update its own list. */
export function useSaveJob(onChange) {
  const toast = useToast()
  const [savingId, setSavingId] = useState(null)

  const toggleSave = useCallback(
    async (job) => {
      setSavingId(job.id)
      try {
        if (job.saved) {
          await unsaveJob(job.id)
          toast.success('Removed from saved jobs')
          onChange(job.id, false)
        } else {
          await saveJob(job.id)
          toast.success('Job saved')
          onChange(job.id, true)
        }
      } catch (err) {
        toast.error(errorMessage(err))
      } finally {
        setSavingId(null)
      }
    },
    [onChange, toast],
  )
  return { toggleSave, savingId }
}
