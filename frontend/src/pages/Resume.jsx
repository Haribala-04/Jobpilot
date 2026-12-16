import { useEffect, useState } from 'react'
import { BarChart3, CheckCircle2, ClipboardList, FileText, Trash2 } from 'lucide-react'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardHeader, CardTitle, CardDescription } from '@/components/ui/card'
import { Segmented } from '@/components/ui/tabs'
import { Skeleton } from '@/components/ui/skeleton'
import PageHeader from '@/components/common/PageHeader'
import EmptyState from '@/components/common/EmptyState'
import ErrorState from '@/components/common/ErrorState'
import ConfirmDialog from '@/components/common/ConfirmDialog'
import UploadZone from '@/components/resume/UploadZone'
import ReviewForm from '@/components/resume/ReviewForm'
import AnalysisPanel from '@/components/resume/AnalysisPanel'
import { useAsync } from '@/hooks/useAsync'
import { useToast } from '@/hooks/useToast'
import * as resumeService from '@/services/resumeService'
import { errorMessage } from '@/utils/errors'
import { formatDateTime } from '@/utils/format'
import { cn } from '@/utils/cn'

const STATUS = { UPLOADED: 'Uploaded', PARSED: 'Needs review', REVIEWED: 'Reviewed' }

export default function Resume() {
  const toast = useToast()
  const { data: resumes, loading, error, reload, setData } = useAsync(resumeService.listResumes, [])
  const [selectedId, setSelectedId] = useState(null)
  const [tab, setTab] = useState('review')
  const [uploading, setUploading] = useState(false)
  const [progress, setProgress] = useState(0)
  const [saving, setSaving] = useState(false)
  const [toDelete, setToDelete] = useState(null)
  const [deleting, setDeleting] = useState(false)
  const [analysis, setAnalysis] = useState({ id: null, data: null, loading: false, error: '' })

  const selected = resumes?.find((r) => r.id === selectedId) ?? null

  useEffect(() => {
    if (resumes?.length && !resumes.some((r) => r.id === selectedId)) {
      setSelectedId((resumes.find((r) => r.active) ?? resumes[0]).id)
    }
  }, [resumes, selectedId])

  useEffect(() => {
    if (tab !== 'analysis' || !selected) return
    let cancelled = false
    setAnalysis({ id: selected.id, data: null, loading: true, error: '' })
    resumeService
      .getResumeAnalysis(selected.id)
      .then((data) => !cancelled && setAnalysis({ id: selected.id, data, loading: false, error: '' }))
      .catch((err) => !cancelled && setAnalysis({ id: selected.id, data: null, loading: false, error: errorMessage(err) }))
    return () => {
      cancelled = true
    }
    // Re-run when the selected resume or its review status changes.
  }, [tab, selected?.id, selected?.status]) // eslint-disable-line react-hooks/exhaustive-deps

  const upload = async (file) => {
    setUploading(true)
    setProgress(0)
    try {
      const created = await resumeService.uploadResume(file, setProgress)
      setData((list) => [created, ...(list ?? [])])
      setSelectedId(created.id)
      setTab('review')
      toast.success('Resume uploaded. Review what was found below.')
    } catch (err) {
      toast.error(errorMessage(err))
    } finally {
      setUploading(false)
    }
  }

  const replace = (updated) => setData((list) => list.map((r) => (r.id === updated.id ? updated : updated.active && r.active ? { ...r, active: false } : r)))

  const save = async (payload) => {
    setSaving(true)
    try {
      const updated = await resumeService.reviewResume(selected.id, payload)
      replace(updated)
      toast.success('Resume details saved. Confirmed skills now count towards your matches.')
    } catch (err) {
      toast.error(errorMessage(err))
    } finally {
      setSaving(false)
    }
  }

  const activate = async (resume) => {
    try {
      const updated = await resumeService.activateResume(resume.id)
      setData((list) => list.map((r) => (r.id === updated.id ? updated : { ...r, active: false })))
      toast.success(`Version ${resume.versionNo} is now your active resume`)
    } catch (err) {
      toast.error(errorMessage(err))
    }
  }

  const remove = async () => {
    setDeleting(true)
    try {
      await resumeService.deleteResume(toDelete.id)
      setData((list) => list.filter((r) => r.id !== toDelete.id))
      toast.success('Resume deleted')
      setToDelete(null)
    } catch (err) {
      toast.error(errorMessage(err))
    } finally {
      setDeleting(false)
    }
  }

  return (
    <div>
      <PageHeader title="Resume" description="Upload a resume, check what we read from it, and keep different versions." />
      {error ? (
        <ErrorState message={error} onRetry={reload} />
      ) : (
        <div className="grid gap-6 lg:grid-cols-[22rem_minmax(0,1fr)]">
          <div className="space-y-6">
            <UploadZone onFile={upload} uploading={uploading} progress={progress} />
            <section aria-labelledby="ver-h">
              <h2 id="ver-h" className="mb-3 font-display text-lg font-semibold">Versions</h2>
              {loading ? (
                <Skeleton className="h-28 w-full" />
              ) : resumes.length === 0 ? (
                <p className="text-sm text-muted-foreground">No resume uploaded yet.</p>
              ) : (
                <ul className="space-y-2">
                  {resumes.map((r) => (
                    <li key={r.id}>
                      <div className={cn('rounded-xl border bg-card p-3 transition-colors', r.id === selectedId && 'border-primary ring-1 ring-primary')}>
                        <button type="button" onClick={() => setSelectedId(r.id)} className="block w-full text-left" aria-current={r.id === selectedId}>
                          <p className="flex items-center gap-2 font-semibold">
                            <FileText className="size-4 text-muted-foreground" aria-hidden="true" />
                            <span className="truncate">Version {r.versionNo}</span>
                            {r.active && <Badge variant="success">Active</Badge>}
                          </p>
                          <p className="mt-0.5 truncate text-[13px] text-muted-foreground">{r.originalFilename}</p>
                          <p className="text-xs text-muted-foreground">
                            {formatDateTime(r.uploadedAt)} &middot; {STATUS[r.status] ?? r.status}
                          </p>
                        </button>
                        <div className="mt-2 flex gap-2">
                          {!r.active && (
                            <Button size="sm" variant="outline" onClick={() => activate(r)}>
                              <CheckCircle2 aria-hidden="true" /> Make active
                            </Button>
                          )}
                          <Button size="sm" variant="ghost" onClick={() => setToDelete(r)} aria-label={`Delete version ${r.versionNo}`}>
                            <Trash2 aria-hidden="true" /> Delete
                          </Button>
                        </div>
                      </div>
                    </li>
                  ))}
                </ul>
              )}
            </section>
          </div>

          <Card className="min-w-0">
            {selected ? (
              <>
                <CardHeader className="gap-3">
                  <div>
                    <CardTitle>Version {selected.versionNo}: {selected.originalFilename}</CardTitle>
                    <CardDescription>{selected.status === 'REVIEWED' ? 'You confirmed these details.' : 'Check each field before confirming.'}</CardDescription>
                  </div>
                  <Segmented
                    ariaLabel="Resume view"
                    value={tab}
                    onChange={setTab}
                    className="self-start"
                    options={[
                      { value: 'review', label: 'Extracted data', icon: ClipboardList },
                      { value: 'analysis', label: 'Analysis', icon: BarChart3 },
                    ]}
                  />
                </CardHeader>
                <CardContent className="pt-4">
                  {tab === 'review' ? (
                    <ReviewForm resume={selected} saving={saving} onSave={save} />
                  ) : analysis.loading || analysis.id !== selected.id ? (
                    <Skeleton className="h-64 w-full" />
                  ) : analysis.error ? (
                    <ErrorState message={analysis.error} />
                  ) : (
                    analysis.data && <AnalysisPanel analysis={analysis.data} />
                  )}
                </CardContent>
              </>
            ) : (
              <CardContent className="p-6">
                <EmptyState icon={FileText} title="Upload your first resume" description="We read the text, find your skills, and let you correct anything before it is used for matching." />
              </CardContent>
            )}
          </Card>
        </div>
      )}

      <ConfirmDialog
        open={Boolean(toDelete)}
        onOpenChange={(o) => !o && setToDelete(null)}
        title="Delete this resume version?"
        description={toDelete ? `Version ${toDelete.versionNo} (${toDelete.originalFilename}) and its extracted data will be removed. This cannot be undone.` : ''}
        confirmLabel="Delete"
        destructive
        busy={deleting}
        onConfirm={remove}
      />
    </div>
  )
}
