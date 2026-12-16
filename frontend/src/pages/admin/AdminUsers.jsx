import { useState } from 'react'
import { Search } from 'lucide-react'
import { Input } from '@/components/ui/input'
import { Select } from '@/components/ui/select'
import { Skeleton } from '@/components/ui/skeleton'
import { Switch } from '@/components/ui/switch'
import { Table, TBody, TD, TH, THead, TR } from '@/components/ui/table'
import PageHeader from '@/components/common/PageHeader'
import ErrorState from '@/components/common/ErrorState'
import Pagination from '@/components/common/Pagination'
import { useAsync } from '@/hooks/useAsync'
import { useAuth } from '@/hooks/useAuth'
import { useDebounce } from '@/hooks/useDebounce'
import { useToast } from '@/hooks/useToast'
import { listUsers, updateUser } from '@/services/adminService'
import { errorMessage } from '@/utils/errors'
import { formatDate } from '@/utils/format'

export default function AdminUsers() {
  const toast = useToast()
  const { user: me } = useAuth()
  const [q, setQ] = useState('')
  const [page, setPage] = useState(0)
  const dq = useDebounce(q)
  const { data, loading, error, reload, setData } = useAsync(() => listUsers({ q: dq || undefined, page, size: 15 }), [dq, page])

  const patch = async (u, changes) => {
    try {
      const saved = await updateUser(u.id, changes)
      setData((d) => ({ ...d, content: d.content.map((x) => (x.id === u.id ? saved : x)) }))
      toast.success('User updated')
    } catch (err) {
      toast.error(errorMessage(err))
    }
  }

  return (
    <div>
      <PageHeader title="Users" description="Change roles or disable accounts." />
      <div className="relative mb-4 max-w-sm">
        <Search className="pointer-events-none absolute left-3 top-1/2 size-4 -translate-y-1/2 text-muted-foreground" aria-hidden="true" />
        <Input className="pl-9" aria-label="Search users by email or name" placeholder="Search by email or name" value={q} onChange={(e) => { setQ(e.target.value); setPage(0) }} />
      </div>
      {error ? (
        <ErrorState message={error} onRetry={reload} />
      ) : loading && !data ? (
        <Skeleton className="h-64 w-full" />
      ) : (
        <>
          <Table>
            <THead><tr><TH>User</TH><TH>Role</TH><TH>Enabled</TH><TH>Joined</TH></tr></THead>
            <TBody>
              {data.content.map((u) => {
                const self = u.id === me?.id
                return (
                  <TR key={u.id}>
                    <TD><p className="font-semibold">{u.fullName || '-'}</p><p className="text-xs text-muted-foreground">{u.email}</p></TD>
                    <TD>
                      <Select className="h-9 w-36" value={u.role} disabled={self} aria-label={`Role for ${u.email}`} onChange={(e) => patch(u, { role: e.target.value })}>
                        <option value="JOB_SEEKER">Job seeker</option>
                        <option value="ADMIN">Admin</option>
                      </Select>
                    </TD>
                    <TD><Switch checked={u.enabled} disabled={self} aria-label={`Account enabled for ${u.email}`} onCheckedChange={(v) => patch(u, { enabled: v })} /></TD>
                    <TD>{formatDate(u.createdAt)}</TD>
                  </TR>
                )
              })}
              {data.content.length === 0 && <TR><TD colSpan={4} className="py-10 text-center text-muted-foreground">No users found.</TD></TR>}
            </TBody>
          </Table>
          <Pagination page={data.page} totalPages={data.totalPages} totalElements={data.totalElements} onPage={setPage} />
        </>
      )}
    </div>
  )
}
