import { useState } from 'react'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import { Dialog, DialogBody, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from '@/components/ui/dialog'
import { Switch } from '@/components/ui/switch'
import { Textarea } from '@/components/ui/textarea'
import { useToast } from '@/hooks/useToast'
import { importCompanies } from '@/services/adminService'
import { parseError } from '@/utils/errors'

const EXAMPLE = `greenhouse:stripe
lever:spotify, Spotify
ashby:ramp, Ramp, ramp.com
https://boards.greenhouse.io/cloudflare`

const STATUS_STYLE = {
  CREATED: { variant: 'success', label: 'Added' },
  SKIPPED: { variant: 'secondary', label: 'Already added' },
  INVALID: { variant: 'danger', label: 'Problem' },
}

/** Paste many companies at once. Nothing is fetched here; jobs arrive at the next collection run. */
export default function BulkImportDialog({ open, onOpenChange, onImported }) {
  const toast = useToast()
  const [text, setText] = useState('')
  const [approved, setApproved] = useState(true)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [result, setResult] = useState(null)

  const close = (o) => {
    if (o) return onOpenChange(true)
    onOpenChange(false)
    setText('')
    setError('')
    setResult(null)
  }

  const submit = async (e) => {
    e.preventDefault()
    setBusy(true)
    setError('')
    try {
      const data = await importCompanies({ text, approved })
      setResult(data)
      if (data.created > 0) {
        toast.success(`${data.created} ${data.created === 1 ? 'company' : 'companies'} added`)
        onImported()
      }
    } catch (err) {
      setError(parseError(err).message)
    } finally {
      setBusy(false)
    }
  }

  return (
    <Dialog open={open} onOpenChange={close}>
      <DialogContent>
        <DialogHeader>
          <DialogTitle>Bulk import companies</DialogTitle>
          <DialogDescription>
            One company per line. Nothing is fetched now: jobs arrive at the next collection run.
          </DialogDescription>
        </DialogHeader>

        {result ? (
          <>
            <DialogBody className="space-y-4">
              <p className="text-sm" role="status">
                <strong>{result.created}</strong> added, <strong>{result.skipped}</strong> already existed,{' '}
                <strong>{result.invalid}</strong> with problems.
              </p>
              <ul className="divide-y divide-border rounded-[10px] border border-border text-sm">
                {result.lines.map((l) => {
                  const s = STATUS_STYLE[l.status] ?? STATUS_STYLE.INVALID
                  return (
                    <li key={`${l.line}-${l.input}`} className="flex items-start justify-between gap-3 px-3 py-2">
                      <div className="min-w-0">
                        <p className="truncate font-mono text-xs">{l.input}</p>
                        <p className="text-xs text-muted-foreground">Line {l.line}: {l.message}</p>
                      </div>
                      <Badge variant={s.variant}>{s.label}</Badge>
                    </li>
                  )
                })}
              </ul>
              {result.created > 0 && (
                <p className="text-sm text-muted-foreground">
                  Next: open <strong>Sources</strong> and click <strong>Run now</strong> to fetch their jobs right away, or wait for the
                  automatic run.
                </p>
              )}
            </DialogBody>
            <DialogFooter>
              {result.invalid > 0 && <Button type="button" variant="outline" onClick={() => setResult(null)}>Fix and retry</Button>}
              <Button type="button" onClick={() => close(false)}>Done</Button>
            </DialogFooter>
          </>
        ) : (
          <form onSubmit={submit} className="flex min-h-0 flex-1 flex-col">
            <DialogBody className="space-y-4">
              <div>
                <label htmlFor="bulk-text" className="mb-1.5 block text-sm font-medium">Companies</label>
                <Textarea
                  id="bulk-text"
                  value={text}
                  onChange={(e) => setText(e.target.value)}
                  rows={8}
                  className="font-mono text-xs"
                  placeholder={EXAMPLE}
                  spellCheck={false}
                  required
                />
                <p className="mt-1.5 text-xs text-muted-foreground">
                  Format: <code>system:token, Company name, careers domain</code>. The name and domain are optional. A public
                  board URL also works. Lines starting with # are ignored. Up to 200 lines.
                </p>
              </div>
              <div className="rounded-[10px] bg-muted px-3 py-2 text-xs text-muted-foreground">
                <p className="mb-1 font-semibold text-foreground">Supported systems</p>
                <p>greenhouse, lever, ashby. Only add boards you have opened in a browser and seen listing jobs.</p>
              </div>
              <div className="flex items-center justify-between">
                <label htmlFor="bulk-approved" className="text-sm font-medium">Approved for collection</label>
                <Switch id="bulk-approved" checked={approved} onCheckedChange={setApproved} />
              </div>
              {error && <p className="text-sm text-danger" role="alert">{error}</p>}
            </DialogBody>
            <DialogFooter>
              <Button type="button" variant="outline" onClick={() => close(false)}>Cancel</Button>
              <Button type="submit" disabled={busy || !text.trim()}>{busy ? 'Importing...' : 'Import companies'}</Button>
            </DialogFooter>
          </form>
        )}
      </DialogContent>
    </Dialog>
  )
}
