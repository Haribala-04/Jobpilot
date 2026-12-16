import { useEffect, useState } from 'react'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Textarea } from '@/components/ui/textarea'
import FormField from '@/components/common/FormField'
import TagInput from '@/components/common/TagInput'
import { joinLines, splitLines } from '@/utils/format'

const LINE_FIELDS = [
  ['education', 'Education', 'One entry per line'],
  ['projects', 'Projects', 'One project per line'],
  ['certifications', 'Certifications', 'One per line'],
  ['internships', 'Internships', 'One per line'],
  ['experience', 'Work experience', 'One role per line'],
]

function toForm(p) {
  return {
    name: p?.name ?? '',
    email: p?.email ?? '',
    phone: p?.phone ?? '',
    graduationYear: p?.graduationYear ?? '',
    skills: p?.skills ?? [],
    languages: p?.languages ?? [],
    frameworks: p?.frameworks ?? [],
    databases: p?.databases ?? [],
    education: joinLines(p?.education),
    projects: joinLines(p?.projects),
    certifications: joinLines(p?.certifications),
    internships: joinLines(p?.internships),
    experience: joinLines(p?.experience),
  }
}

/** Lets the candidate correct everything that was extracted. Only user-confirmed data is saved. */
export default function ReviewForm({ resume, saving, onSave }) {
  const [form, setForm] = useState(() => toForm(resume.parsed))
  useEffect(() => {
    setForm(toForm(resume.parsed))
  }, [resume])

  const set = (key) => (e) => setForm((f) => ({ ...f, [key]: e.target.value }))
  const setList = (key) => (v) => setForm((f) => ({ ...f, [key]: v }))

  const submit = (e) => {
    e.preventDefault()
    const parsed = {
      name: form.name || null,
      email: form.email || null,
      phone: form.phone || null,
      graduationYear: form.graduationYear ? Number(form.graduationYear) : null,
      skills: form.skills,
      languages: form.languages,
      frameworks: form.frameworks,
      databases: form.databases,
      education: splitLines(form.education),
      projects: splitLines(form.projects),
      certifications: splitLines(form.certifications),
      internships: splitLines(form.internships),
      experience: splitLines(form.experience),
    }
    const confirmedSkills = [...new Set([...form.skills, ...form.languages, ...form.frameworks, ...form.databases])]
    onSave({ parsed, confirmedSkills })
  }

  return (
    <form onSubmit={submit} className="space-y-5">
      <p className="rounded-lg bg-muted px-3 py-2 text-sm text-muted-foreground">
        Everything below was read from your file. Nothing is added by guesswork. Correct anything that is wrong, remove what does not apply, then confirm.
      </p>
      <div className="grid gap-4 sm:grid-cols-2">
        <FormField label="Name">{(p) => <Input {...p} value={form.name} onChange={set('name')} />}</FormField>
        <FormField label="Email">{(p) => <Input {...p} type="email" value={form.email} onChange={set('email')} />}</FormField>
        <FormField label="Phone">{(p) => <Input {...p} value={form.phone} onChange={set('phone')} />}</FormField>
        <FormField label="Graduation year">
          {(p) => <Input {...p} type="number" min="1990" max="2100" value={form.graduationYear} onChange={set('graduationYear')} />}
        </FormField>
      </div>
      <TagInput label="Skills" value={form.skills} onChange={setList('skills')} hint="These are used for job matching once confirmed." />
      <TagInput label="Programming languages" value={form.languages} onChange={setList('languages')} />
      <TagInput label="Frameworks and libraries" value={form.frameworks} onChange={setList('frameworks')} />
      <TagInput label="Databases" value={form.databases} onChange={setList('databases')} />
      {LINE_FIELDS.map(([key, label, hint]) => (
        <FormField key={key} label={label} hint={hint}>
          {(p) => <Textarea {...p} value={form[key]} onChange={set(key)} />}
        </FormField>
      ))}
      <div className="flex justify-end">
        <Button type="submit" disabled={saving}>
          {saving ? 'Saving...' : 'Confirm and save'}
        </Button>
      </div>
    </form>
  )
}
