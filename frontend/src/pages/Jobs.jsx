import { useEffect, useMemo, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { Briefcase, GitCompare, SlidersHorizontal } from 'lucide-react'
import { Button, buttonVariants } from '@/components/ui/button'
import { Card } from '@/components/ui/card'
import { Select } from '@/components/ui/select'
import PageHeader from '@/components/common/PageHeader'
import EmptyState from '@/components/common/EmptyState'
import ErrorState from '@/components/common/ErrorState'
import Pagination from '@/components/common/Pagination'
import JobFilters from '@/components/jobs/JobFilters'
import JobList, { JobListSkeleton } from '@/components/jobs/JobList'
import { useAsync } from '@/hooks/useAsync'
import { useCompare } from '@/hooks/useCompare'
import { useSaveJob } from '@/hooks/useSaveJob'
import { useToast } from '@/hooks/useToast'
import { getJobFilters, searchJobs } from '@/services/jobService'
import { FILTER_KEYS, SORT_OPTIONS } from '@/utils/constants'

const PAGE_SIZE = 10

export default function Jobs() {
  const [params, setParams] = useSearchParams()
  const toast = useToast()
  const compare = useCompare()
  const [showFilters, setShowFilters] = useState(false)
  const [options, setOptions] = useState(null)

  const values = useMemo(() => Object.fromEntries(FILTER_KEYS.map((k) => [k, params.get(k) ?? ''])), [params])
  const sort = params.get('sort') || 'newest'
  const page = Math.max(0, Number(params.get('page') || 0))
  const query = params.toString()

  useEffect(() => {
    getJobFilters().then(setOptions).catch(() => setOptions({ locations: [], employmentTypes: [] }))
  }, [])

  const { data, loading, error, reload, setData } = useAsync(() => {
    const q = {}
    FILTER_KEYS.forEach((k) => values[k] && (q[k] = values[k]))
    return searchJobs({ ...q, sort, page, size: PAGE_SIZE })
  }, [query])

  const { toggleSave, savingId } = useSaveJob((id, saved) =>
    setData((d) => (d ? { ...d, content: d.content.map((j) => (j.id === id ? { ...j, saved } : j)) } : d)),
  )

  const update = (changes) => {
    const next = new URLSearchParams(params)
    Object.entries(changes).forEach(([k, v]) => (v ? next.set(k, v) : next.delete(k)))
    setParams(next)
  }
  const apply = (draft) => {
    const changes = { page: '' }
    FILTER_KEYS.forEach((k) => (changes[k] = (draft[k] ?? '').toString().trim()))
    update(changes)
    setShowFilters(false)
  }
  const clear = () => {
    const next = new URLSearchParams()
    if (sort !== 'newest') next.set('sort', sort)
    setParams(next)
  }

  const onToggleCompare = (id) => {
    if (compare.toggle(id) === false) toast.info(`You can compare up to ${compare.max} jobs at a time.`)
  }
  const hasFilters = FILTER_KEYS.some((k) => values[k])

  return (
    <div>
      <PageHeader
        title="Find jobs"
        description="Jobs collected from official company career sources. Matches are scored against your profile and resume."
        actions={
          <Button variant="outline" className="lg:hidden" onClick={() => setShowFilters((s) => !s)} aria-expanded={showFilters}>
            <SlidersHorizontal aria-hidden="true" /> Filters
          </Button>
        }
      />
      <div className="grid gap-6 lg:grid-cols-[18rem_minmax(0,1fr)]">
        <Card className={`${showFilters ? 'block' : 'hidden'} h-fit p-5 lg:sticky lg:top-24 lg:block`}>
          <JobFilters values={values} options={options} onApply={apply} onClear={clear} />
        </Card>

        <section aria-label="Job results" className="min-w-0">
          <div className="mb-4 flex flex-wrap items-center justify-between gap-3">
            <p className="text-sm text-muted-foreground" aria-live="polite">
              {loading ? 'Searching...' : data ? `${data.totalElements} job${data.totalElements === 1 ? '' : 's'} found` : ''}
            </p>
            <label className="flex items-center gap-2 text-sm font-medium">
              Sort by
              <Select className="h-9 w-44" value={sort} onChange={(e) => update({ sort: e.target.value === 'newest' ? '' : e.target.value, page: '' })}>
                {SORT_OPTIONS.map((o) => (
                  <option key={o.value} value={o.value}>
                    {o.label}
                  </option>
                ))}
              </Select>
            </label>
          </div>

          {error ? (
            <ErrorState message={error} onRetry={reload} />
          ) : loading && !data ? (
            <JobListSkeleton />
          ) : data.content.length === 0 ? (
            hasFilters ? (
              <EmptyState
                icon={Briefcase}
                title="No jobs match these filters"
                description="Try removing a filter or searching with fewer keywords."
                action={<Button variant="outline" onClick={clear}>Clear filters</Button>}
              />
            ) : (
              <EmptyState
                icon={Briefcase}
                title="No jobs have been collected yet"
                description="Jobs appear after an administrator adds companies and runs a collection from the admin area. Check back soon."
              />
            )
          ) : (
            <div className={loading ? 'opacity-60 transition-opacity' : 'transition-opacity'}>
              <JobList jobs={data.content} onToggleSave={toggleSave} savingId={savingId} compareIds={compare.ids} onToggleCompare={onToggleCompare} />
              <Pagination
                page={data.page}
                totalPages={data.totalPages}
                totalElements={data.totalElements}
                onPage={(p) => {
                  update({ page: p ? String(p) : '' })
                  window.scrollTo({ top: 0, behavior: 'smooth' })
                }}
              />
            </div>
          )}
        </section>
      </div>

      {compare.ids.length > 0 && (
        <div className="fixed inset-x-0 bottom-4 z-30 flex justify-center px-4" role="region" aria-label="Job comparison">
          <div className="pop-in flex items-center gap-3 rounded-2xl border bg-card px-4 py-3 shadow-xl">
            <GitCompare className="size-5 text-primary" aria-hidden="true" />
            <span className="text-sm font-medium">{compare.ids.length} selected</span>
            <Button variant="ghost" size="sm" onClick={compare.clear}>
              Clear
            </Button>
            {compare.ids.length >= 2 ? (
              <Link to={`/app/jobs/compare?ids=${compare.ids.join(',')}`} className={buttonVariants({ size: 'sm' })}>
                Compare
              </Link>
            ) : (
              <span className="text-xs text-muted-foreground">Pick at least 2</span>
            )}
          </div>
        </div>
      )}
    </div>
  )
}
