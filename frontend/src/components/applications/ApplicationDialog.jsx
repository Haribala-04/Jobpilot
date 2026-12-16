import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { Trash2 } from 'lucide-react'
import { Dialog, DialogBody, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from '@/components/ui/dialog'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Select } from '@/components/ui/select'
import { Textarea } from '@/components/ui/textarea'
import FormField from '@/components/common/FormField'
import HistoryTimeline from './HistoryTimeline'
import { APPLICATION_STATUSES } from '@/utils/constants'
import { fromLocalInput, statusLabel, toLocalInput } from '@/utils/format'
import { parseError } from '@/utils/errors'
import { useToast } from '@/hooks/useToast'
import * as applicationService from '@/services/applicationService'

const EMPTY = { status: 'APPLIED', appliedOn: '', notes: '', interviewAt: '', reminderAt: '' }

/**
 * Create (pass `job`) or edit (pass `application`) a tracked application.
 * Status is always changed by the user: JobPilot does not know your real application status.
 */
export default function ApplicationDialog({ open, onOpenChange, application, job, onSaved, onDeleted }) {
  const toast = useToast()
  const editing = Boolean(application)
  const [form, setForm] = useState(EMPTY)
  const [errors, setErrors] = useState({})
  const [saving, setSaving] = useState(false)
  const [history, setHistory] = useState([])

  useEffect(() => {
    if (!open) return
    setErrors({})
    if (application) {
      setForm({
        status: application.status,
        appliedOn: application.appliedOn ?? '',
        notes: application.notes ?? '',
        interviewAt: toLocalInput(application.interviewAt),
        reminderAt: toLocalInput(application.reminderAt),
      })
      applicationService.getApplicationHistory(application.id).then(setHistory).catch(() => setHistory([]))
    } else {
      setForm(EMPTY)
      setHistory([])
    }
  }, [open, application])

  const set = (key) => (e) => setForm((f) => ({ ...f, [key]: e.target.value }))

  const save = async (e) => {
    e.preventDefault()
    setSaving(true)
    setErrors({})
    const body = {
      status: form.status,
      appliedOn: form.appliedOn || null,
      notes: form.notes || null,
      interviewAt: fromLocalInput(form.interviewAt),
      reminderAt: fromLocalInput(form.reminderAt),
    }
    try {
      const saved = editing
        ? await applicationService.updateApplication(application.id, body)
        : await applicationService.createApplication({ jobId: job.id, ...body })
      toast.success(editing ? 'Application updated' : 'Application tracked')
      onSaved?.(saved)
      onOpenChange(false)
    } catch (err) {
      const { message, fieldErrors } = parseError(err)
      setErrors(fieldErrors)
      toast.error(message)
    } finally {
      setSaving(false)
    }
  }

  const remove = async () => {
    setSaving(true)
    try {
      await applicationService.deleteApplication(application.id)
      toast.success('Application removed from tracker')
      onDeleted?.(application)
      onOpenChange(false)
    } catch (err) {
      toast.error(parseError(err).message)
    } finally {
      setSaving(false)
    }
  }

  const title = application?.jobTitle ?? job?.title ?? 'Application'
  const company = application?.companyName ?? job?.companyName

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-w-xl">
        <DialogHeader>
          <DialogTitle>{editing ? 'Edit application' : 'Track this application'}</DialogTitle>
          <DialogDescription>
            {title}
            {company ? ` at ${company}` : ''}. Update the status yourself as things progress.
          </DialogDescription>
        </DialogHeader>
        <form onSubmit={save} className="flex min-h-0 flex-1 flex-col">
          <DialogBody className="space-y-4">
            <div className="grid gap-4 sm:grid-cols-2">
              <FormField label="Status" error={errors.status}>
                {(p) => (
                  <Select {...p} value={form.status} onChange={set('status')}>
                    {APPLICATION_STATUSES.map((s) => (
                      <option key={s} value={s}>
                        {statusLabel(s)}
                      </option>
                    ))}
                  </Select>
                )}
              </FormField>
              <FormField label="Date applied" error={errors.appliedOn}>
                {(p) => <Input {...p} type="date" value={form.appliedOn} onChange={set('appliedOn')} />}
              </FormField>
              <FormField label="Interview date and time" error={errors.interviewAt}>
                {(p) => <Input {...p} type="datetime-local" value={form.interviewAt} onChange={set('interviewAt')} />}
              </FormField>
              <FormField label="Reminder" error={errors.reminderAt}>
                {(p) => <Input {...p} type="datetime-local" value={form.reminderAt} onChange={set('reminderAt')} />}
              </FormField>
            </div>
            <FormField label="Notes" error={errors.notes}>
              {(p) => <Textarea {...p} value={form.notes} onChange={set('notes')} placeholder="Recruiter name, next steps, questions to ask..." maxLength={4000} />}
            </FormField>
            {editing && (
              <div>
                <h4 className="mb-3 text-sm font-semibold">History</h4>
                <HistoryTimeline history={history} />
                <Link to={`/app/jobs/${application.jobId}`} className="mt-3 inline-block text-sm font-semibold text-primary hover:underline">
                  View job details
                </Link>
              </div>
            )}
          </DialogBody>
          <DialogFooter className="justify-between">
            {editing ? (
              <Button type="button" variant="destructive" onClick={remove} disabled={saving}>
                <Trash2 aria-hidden="true" /> Remove
              </Button>
            ) : (
              <span />
            )}
            <div className="flex gap-2">
              <Button type="button" variant="outline" onClick={() => onOpenChange(false)}>
                Cancel
              </Button>
              <Button type="submit" disabled={saving}>
                {saving ? 'Saving...' : 'Save'}
              </Button>
            </div>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  )
}
