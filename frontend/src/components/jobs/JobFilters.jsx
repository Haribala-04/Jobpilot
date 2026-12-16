import { useEffect, useState } from 'react'
import { Search, X } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Select } from '@/components/ui/select'
import FormField from '@/components/common/FormField'
import { FILTER_KEYS, MATCH_OPTIONS, POSTED_WITHIN_OPTIONS, VERIFICATION_OPTIONS, WORK_MODES } from '@/utils/constants'
import { titleCase } from '@/utils/format'

/** Draft-and-apply filter form. `values` come from the URL; Apply writes them back. */
export default function JobFilters({ values, options, onApply, onClear }) {
  const [draft, setDraft] = useState(values)
  useEffect(() => {
    setDraft(values)
  }, [values])

  const set = (key) => (e) => setDraft((d) => ({ ...d, [key]: e.target.value }))
  const submit = (e) => {
    e.preventDefault()
    onApply(draft)
  }
  const activeCount = FILTER_KEYS.filter((k) => values[k]).length

  return (
    <form onSubmit={submit} className="space-y-4" aria-label="Job filters">
      <FormField label="Job title or keyword">
        {(p) => (
          <div className="relative">
            <Search className="pointer-events-none absolute left-3 top-1/2 size-4 -translate-y-1/2 text-muted-foreground" aria-hidden="true" />
            <Input {...p} className="pl-9" value={draft.q ?? ''} onChange={set('q')} placeholder="e.g. backend developer" />
          </div>
        )}
      </FormField>
      <FormField label="Company">
        {(p) => <Input {...p} value={draft.company ?? ''} onChange={set('company')} placeholder="Company name" />}
      </FormField>
      <FormField label="Skills" hint="Comma separated, e.g. Java, SQL">
        {(p) => <Input {...p} value={draft.skills ?? ''} onChange={set('skills')} placeholder="Java, React" />}
      </FormField>
      <FormField label="Location">
        {(p) => (
          <>
            <Input {...p} list="job-locations" value={draft.location ?? ''} onChange={set('location')} placeholder="City or country" />
            <datalist id="job-locations">
              {(options?.locations ?? []).map((l) => (
                <option key={l} value={l} />
              ))}
            </datalist>
          </>
        )}
      </FormField>
      <div className="grid grid-cols-2 gap-3">
        <FormField label="Experience (yrs)">
          {(p) => <Input {...p} type="number" min="0" max="40" value={draft.exp ?? ''} onChange={set('exp')} placeholder="0" />}
        </FormField>
        <FormField label="Graduation year">
          {(p) => <Input {...p} type="number" min="1990" max="2100" value={draft.gradYear ?? ''} onChange={set('gradYear')} placeholder="2026" />}
        </FormField>
      </div>
      <FormField label="Employment type">
        {(p) => (
          <Select {...p} value={draft.type ?? ''} onChange={set('type')}>
            <option value="">Any type</option>
            {(options?.employmentTypes ?? []).map((t) => (
              <option key={t} value={t}>
                {t}
              </option>
            ))}
          </Select>
        )}
      </FormField>
      <FormField label="Work mode">
        {(p) => (
          <Select {...p} value={draft.mode ?? ''} onChange={set('mode')}>
            <option value="">Any mode</option>
            {WORK_MODES.map((m) => (
              <option key={m.value} value={m.value}>
                {m.label}
              </option>
            ))}
          </Select>
        )}
      </FormField>
      <div className="grid grid-cols-2 gap-3">
        <FormField label="Min salary">
          {(p) => <Input {...p} type="number" min="0" value={draft.salaryMin ?? ''} onChange={set('salaryMin')} />}
        </FormField>
        <FormField label="Max salary">
          {(p) => <Input {...p} type="number" min="0" value={draft.salaryMax ?? ''} onChange={set('salaryMax')} />}
        </FormField>
      </div>
      <FormField label="Match percentage">
        {(p) => (
          <Select {...p} value={draft.minMatch ?? ''} onChange={set('minMatch')}>
            <option value="">Any match</option>
            {MATCH_OPTIONS.map((m) => (
              <option key={m.value} value={m.value}>
                {m.label}
              </option>
            ))}
          </Select>
        )}
      </FormField>
      <FormField label="Date posted">
        {(p) => (
          <Select {...p} value={draft.postedWithin ?? ''} onChange={set('postedWithin')}>
            <option value="">Any time</option>
            {POSTED_WITHIN_OPTIONS.map((m) => (
              <option key={m.value} value={m.value}>
                {m.label}
              </option>
            ))}
          </Select>
        )}
      </FormField>
      <FormField label="Verification status">
        {(p) => (
          <Select {...p} value={draft.verification ?? ''} onChange={set('verification')}>
            <option value="">Any status</option>
            {VERIFICATION_OPTIONS.map((v) => (
              <option key={v} value={v}>
                {titleCase(v)}
              </option>
            ))}
          </Select>
        )}
      </FormField>
      <div className="flex gap-2 pt-1">
        <Button type="submit" className="flex-1">
          Apply filters
        </Button>
        <Button type="button" variant="outline" onClick={onClear} disabled={!activeCount}>
          <X aria-hidden="true" /> Clear{activeCount ? ` (${activeCount})` : ''}
        </Button>
      </div>
    </form>
  )
}
