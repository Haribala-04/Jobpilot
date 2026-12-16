import { useEffect, useState } from 'react'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardHeader, CardTitle, CardDescription } from '@/components/ui/card'
import { Input } from '@/components/ui/input'
import { Select } from '@/components/ui/select'
import { Skeleton } from '@/components/ui/skeleton'
import PageHeader from '@/components/common/PageHeader'
import ErrorState from '@/components/common/ErrorState'
import FormField from '@/components/common/FormField'
import TagInput from '@/components/common/TagInput'
import { useAsync } from '@/hooks/useAsync'
import { useToast } from '@/hooks/useToast'
import { getProfile, updateProfile } from '@/services/profileService'
import { EXPERIENCE_LEVELS, PROFILE_WORK_MODES } from '@/utils/constants'
import { parseError } from '@/utils/errors'

const EMPTY = {
  fullName: '', email: '', phone: '', currentLocation: '', qualification: '', collegeName: '', graduationYear: '',
  experienceLevel: '', skills: [], preferredRoles: [], preferredLocations: [], preferredWorkMode: '',
  expectedSalaryMin: '', expectedSalaryMax: '', salaryCurrency: 'INR', githubUrl: '', linkedinUrl: '',
}

function fromApi(p) {
  const f = { ...EMPTY }
  Object.keys(EMPTY).forEach((k) => {
    if (p[k] != null) f[k] = p[k]
  })
  return f
}

export default function Profile() {
  const toast = useToast()
  const { data, loading, error, reload } = useAsync(getProfile, [])
  const [form, setForm] = useState(EMPTY)
  const [errors, setErrors] = useState({})
  const [saving, setSaving] = useState(false)

  useEffect(() => {
    if (data) setForm(fromApi(data))
  }, [data])

  const set = (key) => (e) => setForm((f) => ({ ...f, [key]: e.target.value }))
  const setList = (key) => (v) => setForm((f) => ({ ...f, [key]: v }))

  const submit = async (e) => {
    e.preventDefault()
    setSaving(true)
    setErrors({})
    const num = (v) => (v === '' || v == null ? null : Number(v))
    const body = {
      ...form,
      graduationYear: num(form.graduationYear),
      expectedSalaryMin: num(form.expectedSalaryMin),
      expectedSalaryMax: num(form.expectedSalaryMax),
      experienceLevel: form.experienceLevel || null,
      preferredWorkMode: form.preferredWorkMode || null,
    }
    try {
      setForm(fromApi(await updateProfile(body)))
      toast.success('Profile saved')
    } catch (err) {
      const { message, fieldErrors } = parseError(err)
      setErrors(fieldErrors)
      toast.error(message)
    } finally {
      setSaving(false)
    }
  }

  if (error) return <ErrorState message={error} onRetry={reload} />
  if (loading) return <Skeleton className="h-96 w-full" />

  return (
    <form onSubmit={submit}>
      <PageHeader
        title="Profile"
        description="The more accurate this is, the better your matches. You can change it any time."
        actions={<Button type="submit" disabled={saving}>{saving ? 'Saving...' : 'Save profile'}</Button>}
      />
      <div className="space-y-6">
        <Card>
          <CardHeader><CardTitle>About you</CardTitle></CardHeader>
          <CardContent className="grid gap-4 sm:grid-cols-2">
            <FormField label="Full name" error={errors.fullName}>{(p) => <Input {...p} required value={form.fullName} onChange={set('fullName')} />}</FormField>
            <FormField label="Email" hint="Your login email cannot be changed here.">{(p) => <Input {...p} value={form.email} disabled readOnly />}</FormField>
            <FormField label="Phone" error={errors.phone}>{(p) => <Input {...p} type="tel" value={form.phone} onChange={set('phone')} />}</FormField>
            <FormField label="Current location" error={errors.currentLocation}>{(p) => <Input {...p} value={form.currentLocation} onChange={set('currentLocation')} />}</FormField>
          </CardContent>
        </Card>

        <Card>
          <CardHeader><CardTitle>Education and experience</CardTitle></CardHeader>
          <CardContent className="grid gap-4 sm:grid-cols-2">
            <FormField label="Qualification" error={errors.qualification}>{(p) => <Input {...p} placeholder="e.g. B.Tech Computer Science" value={form.qualification} onChange={set('qualification')} />}</FormField>
            <FormField label="College" error={errors.collegeName}>{(p) => <Input {...p} value={form.collegeName} onChange={set('collegeName')} />}</FormField>
            <FormField label="Graduation year" error={errors.graduationYear}>{(p) => <Input {...p} type="number" min="1990" max="2100" value={form.graduationYear} onChange={set('graduationYear')} />}</FormField>
            <FormField label="Experience level" error={errors.experienceLevel}>
              {(p) => (
                <Select {...p} value={form.experienceLevel} onChange={set('experienceLevel')}>
                  <option value="">Select level</option>
                  {EXPERIENCE_LEVELS.map((l) => <option key={l.value} value={l.value}>{l.label}</option>)}
                </Select>
              )}
            </FormField>
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle>Skills and preferences</CardTitle>
            <CardDescription>Skills here are combined with the skills you confirm on your resume.</CardDescription>
          </CardHeader>
          <CardContent className="space-y-4">
            <TagInput label="Technical skills" value={form.skills} onChange={setList('skills')} placeholder="e.g. Java, React, SQL" />
            <TagInput label="Preferred job roles" value={form.preferredRoles} onChange={setList('preferredRoles')} placeholder="e.g. Backend Developer" />
            <TagInput label="Preferred locations" value={form.preferredLocations} onChange={setList('preferredLocations')} placeholder="e.g. Chennai, Remote" />
            <div className="grid gap-4 sm:grid-cols-2">
              <FormField label="Preferred work mode">
                {(p) => (
                  <Select {...p} value={form.preferredWorkMode} onChange={set('preferredWorkMode')}>
                    <option value="">No preference</option>
                    {PROFILE_WORK_MODES.map((m) => <option key={m.value} value={m.value}>{m.label}</option>)}
                  </Select>
                )}
              </FormField>
              <FormField label="Salary currency">{(p) => <Input {...p} maxLength={8} value={form.salaryCurrency} onChange={set('salaryCurrency')} />}</FormField>
              <FormField label="Expected salary (min, per year)" error={errors.expectedSalaryMin}>{(p) => <Input {...p} type="number" min="0" value={form.expectedSalaryMin} onChange={set('expectedSalaryMin')} />}</FormField>
              <FormField label="Expected salary (max, per year)" error={errors.expectedSalaryMax}>{(p) => <Input {...p} type="number" min="0" value={form.expectedSalaryMax} onChange={set('expectedSalaryMax')} />}</FormField>
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardHeader><CardTitle>Links</CardTitle></CardHeader>
          <CardContent className="grid gap-4 sm:grid-cols-2">
            <FormField label="GitHub profile" error={errors.githubUrl}>{(p) => <Input {...p} type="url" placeholder="https://github.com/your-name" value={form.githubUrl} onChange={set('githubUrl')} />}</FormField>
            <FormField label="LinkedIn profile" error={errors.linkedinUrl}>{(p) => <Input {...p} type="url" placeholder="https://linkedin.com/in/your-name" value={form.linkedinUrl} onChange={set('linkedinUrl')} />}</FormField>
          </CardContent>
        </Card>
        <div className="flex justify-end"><Button type="submit" size="lg" disabled={saving}>{saving ? 'Saving...' : 'Save profile'}</Button></div>
      </div>
    </form>
  )
}
