import { useState } from 'react'
import { ListPlus, Pencil, Plus, Trash2 } from 'lucide-react'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import { Dialog, DialogBody, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from '@/components/ui/dialog'
import { Input } from '@/components/ui/input'
import { Select } from '@/components/ui/select'
import { Skeleton } from '@/components/ui/skeleton'
import { Switch } from '@/components/ui/switch'
import { Table, TBody, TD, TH, THead, TR } from '@/components/ui/table'
import BulkImportDialog from '@/components/admin/BulkImportDialog'
import PageHeader from '@/components/common/PageHeader'
import EmptyState from '@/components/common/EmptyState'
import ErrorState from '@/components/common/ErrorState'
import FormField from '@/components/common/FormField'
import ConfirmDialog from '@/components/common/ConfirmDialog'
import { useAsync } from '@/hooks/useAsync'
import { useToast } from '@/hooks/useToast'
import { createCompany, deleteCompany, listAdminCompanies, updateCompany } from '@/services/adminService'
import { ATS_TYPES } from '@/utils/constants'
import { parseError } from '@/utils/errors'
import { Building2 } from 'lucide-react'

const EMPTY = { name: '', website: '', careersDomain: '', atsType: 'GREENHOUSE', atsBoardToken: '', approved: true }

export default function AdminCompanies() {
  const toast = useToast()
  const { data, loading, error, reload } = useAsync(listAdminCompanies, [])
  const [editing, setEditing] = useState(null) // null | 'new' | company
  const [form, setForm] = useState(EMPTY)
  const [errors, setErrors] = useState({})
  const [saving, setSaving] = useState(false)
  const [toDelete, setToDelete] = useState(null)
  const [bulkOpen, setBulkOpen] = useState(false)

  const open = (company) => {
    setErrors({})
    setForm(company === 'new' ? EMPTY : { name: company.name, website: company.website ?? '', careersDomain: company.careersDomain ?? '', atsType: company.atsType, atsBoardToken: company.atsBoardToken ?? '', approved: company.approved })
    setEditing(company)
  }
  const set = (k) => (e) => setForm((f) => ({ ...f, [k]: e.target.value }))

  const save = async (e) => {
    e.preventDefault()
    setSaving(true)
    setErrors({})
    try {
      if (editing === 'new') await createCompany(form)
      else await updateCompany(editing.id, form)
      toast.success(editing === 'new' ? 'Company added' : 'Company updated')
      setEditing(null)
      reload()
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
      await deleteCompany(toDelete.id)
      toast.success('Company deleted')
      setToDelete(null)
      reload()
    } catch (err) {
      toast.error(parseError(err).message)
    } finally {
      setSaving(false)
    }
  }

  return (
    <div>
      <PageHeader
        title="Companies"
        description="Collection runs fetch jobs for each approved company using its public ATS board token."
        actions={(
          <div className="flex gap-2">
            <Button variant="outline" onClick={() => setBulkOpen(true)}><ListPlus aria-hidden="true" /> Bulk import</Button>
            <Button onClick={() => open('new')}><Plus aria-hidden="true" /> Add company</Button>
          </div>
        )}
      />
      {error ? (
        <ErrorState message={error} onRetry={reload} />
      ) : loading ? (
        <Skeleton className="h-64 w-full" />
      ) : data.length === 0 ? (
        <EmptyState icon={Building2} title="No companies yet" description="Add a company with its ATS type and board token (the identifier in its public job board URL), then run a collection from Sources." action={<Button onClick={() => open('new')}>Add company</Button>} />
      ) : (
        <Table>
          <THead><tr><TH>Company</TH><TH>ATS</TH><TH>Board token</TH><TH>Careers domain</TH><TH>Status</TH><TH><span className="sr-only">Actions</span></TH></tr></THead>
          <TBody>
            {data.map((c) => (
              <TR key={c.id}>
                <TD><p className="font-semibold">{c.name}</p><p className="text-xs text-muted-foreground">{c.website}</p></TD>
                <TD>{c.atsType}</TD>
                <TD className="font-mono text-xs">{c.atsBoardToken || '-'}</TD>
                <TD>{c.careersDomain || '-'}</TD>
                <TD><Badge variant={c.approved ? 'success' : 'secondary'}>{c.approved ? 'Approved' : 'Not approved'}</Badge></TD>
                <TD className="text-right">
                  <Button size="icon-sm" variant="ghost" onClick={() => open(c)} aria-label={`Edit ${c.name}`}><Pencil /></Button>
                  <Button size="icon-sm" variant="ghost" onClick={() => setToDelete(c)} aria-label={`Delete ${c.name}`}><Trash2 /></Button>
                </TD>
              </TR>
            ))}
          </TBody>
        </Table>
      )}

      <Dialog open={Boolean(editing)} onOpenChange={(o) => !o && setEditing(null)}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>{editing === 'new' ? 'Add company' : 'Edit company'}</DialogTitle>
            <DialogDescription>Only add boards you have confirmed exist publicly. Jobs are never created by hand.</DialogDescription>
          </DialogHeader>
          <form onSubmit={save} className="flex min-h-0 flex-1 flex-col">
            <DialogBody className="space-y-4">
              <FormField label="Company name" error={errors.name}>{(p) => <Input {...p} required value={form.name} onChange={set('name')} />}</FormField>
              <FormField label="Website" error={errors.website}>{(p) => <Input {...p} type="url" placeholder="https://" value={form.website} onChange={set('website')} />}</FormField>
              <FormField label="Careers domain" error={errors.careersDomain} hint="Host of the company's own careers site. Apply links on this domain are marked Verified official.">
                {(p) => <Input {...p} placeholder="careers.example.com" value={form.careersDomain} onChange={set('careersDomain')} />}
              </FormField>
              <div className="grid gap-4 sm:grid-cols-2">
                <FormField label="ATS type" error={errors.atsType}>
                  {(p) => <Select {...p} value={form.atsType} onChange={set('atsType')}>{ATS_TYPES.map((a) => <option key={a.value} value={a.value}>{a.label}</option>)}</Select>}
                </FormField>
                <FormField label="Board token" error={errors.atsBoardToken} hint="The name in the public board URL.">
                  {(p) => <Input {...p} value={form.atsBoardToken} onChange={set('atsBoardToken')} />}
                </FormField>
              </div>
              <div className="flex items-center justify-between">
                <label htmlFor="approved" className="text-sm font-medium">Approved for collection</label>
                <Switch id="approved" checked={form.approved} onCheckedChange={(v) => setForm((f) => ({ ...f, approved: v }))} />
              </div>
            </DialogBody>
            <DialogFooter>
              <Button type="button" variant="outline" onClick={() => setEditing(null)}>Cancel</Button>
              <Button type="submit" disabled={saving}>{saving ? 'Saving...' : 'Save company'}</Button>
            </DialogFooter>
          </form>
        </DialogContent>
      </Dialog>

      <BulkImportDialog open={bulkOpen} onOpenChange={setBulkOpen} onImported={reload} />

      <ConfirmDialog open={Boolean(toDelete)} onOpenChange={(o) => !o && setToDelete(null)} title="Delete this company?" description={toDelete ? `${toDelete.name} will be removed. The server may refuse if it still has jobs.` : ''} confirmLabel="Delete" destructive busy={saving} onConfirm={remove} />
    </div>
  )
}
