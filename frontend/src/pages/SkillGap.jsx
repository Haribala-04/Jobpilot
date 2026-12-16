import { useEffect, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { CircleCheck, CircleX, GraduationCap, Route, TrendingUp } from 'lucide-react'
import { buttonVariants } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Segmented } from '@/components/ui/tabs'
import { Select } from '@/components/ui/select'
import { Skeleton } from '@/components/ui/skeleton'
import PageHeader from '@/components/common/PageHeader'
import ErrorState from '@/components/common/ErrorState'
import EmptyState from '@/components/common/EmptyState'
import SkillChips from '@/components/common/SkillChips'
import { useAsync } from '@/hooks/useAsync'
import { getOverallSkillGap, getSkillGap } from '@/services/dashboardService'
import { getRecommended, getSavedJobs } from '@/services/jobService'

export default function SkillGap() {
  const [params, setParams] = useSearchParams()
  const jobId = params.get('jobId') ?? ''
  const mode = jobId || params.get('mode') === 'job' ? 'job' : 'overall'

  const jobs = useAsync(async () => {
    const [saved, rec] = await Promise.all([getSavedJobs().catch(() => []), getRecommended(20).catch(() => [])])
    const seen = new Map()
    ;[...saved, ...rec].forEach((j) => seen.set(j.id, j))
    return [...seen.values()]
  }, [])

  const [selected, setSelected] = useState(jobId)
  useEffect(() => {
    setSelected(jobId)
  }, [jobId])

  const { data, loading, error, reload } = useAsync(() => {
    if (mode === 'overall') return getOverallSkillGap()
    return jobId ? getSkillGap(jobId) : Promise.resolve(null)
  }, [mode, jobId])

  const setMode = (m) => setParams(m === 'overall' ? {} : { mode: 'job' })

  return (
    <div>
      <PageHeader title="Skill gap" description="See which skills you already have, which are missing, and a simple order to learn them in." />
      <Segmented
        ariaLabel="Skill gap scope"
        value={mode}
        onChange={setMode}
        className="mb-5"
        options={[
          { value: 'overall', label: 'Overall', icon: TrendingUp },
          { value: 'job', label: 'For one job', icon: GraduationCap },
        ]}
      />

      {mode === 'job' && (
        <div className="mb-6 max-w-xl">
          <label htmlFor="gap-job" className="mb-1.5 block text-sm font-medium">Choose a saved or recommended job</label>
          <Select id="gap-job" value={selected} onChange={(e) => { setSelected(e.target.value); setParams(e.target.value ? { jobId: e.target.value } : { mode: 'job' }) }}>
            <option value="">Select a job</option>
            {(jobs.data ?? []).map((j) => (
              <option key={j.id} value={j.id}>{j.title} - {j.companyName}</option>
            ))}
          </Select>
        </div>
      )}

      {error ? (
        <ErrorState message={error} onRetry={reload} />
      ) : mode === 'job' && !jobId ? (
        <EmptyState icon={GraduationCap} title="Pick a job to analyse" description="Your saved and recommended jobs are listed above." action={<Link to="/app/jobs" className={buttonVariants({ variant: 'outline' })}>Browse jobs</Link>} />
      ) : loading ? (
        <Skeleton className="h-80 w-full" />
      ) : data ? (
        <div className="grid gap-6 lg:grid-cols-2">
          <p className="text-sm text-muted-foreground lg:col-span-2">
            {data.jobTitle ? <>Based on <strong className="text-foreground">{data.jobTitle}</strong>.</> : data.basis}
          </p>
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2"><CircleCheck className="size-5 text-success" aria-hidden="true" /> Skills you have</CardTitle>
            </CardHeader>
            <CardContent><SkillChips skills={data.haveSkills} variant="success" emptyText="No matching skills yet. Add skills to your profile or resume." /></CardContent>
          </Card>
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2"><CircleX className="size-5 text-danger" aria-hidden="true" /> Missing skills</CardTitle>
            </CardHeader>
            <CardContent><SkillChips skills={data.missingSkills} variant="danger" emptyText="Nothing missing. You cover the listed skills." /></CardContent>
          </Card>
          <Card className="lg:col-span-2">
            <CardHeader>
              <CardTitle>Skills to strengthen</CardTitle>
              <CardDescription>Preferred or nice-to-have skills that would improve your fit.</CardDescription>
            </CardHeader>
            <CardContent><SkillChips skills={data.skillsToImprove} variant="warning" emptyText="No extra skills suggested." /></CardContent>
          </Card>
          {data.learningTopics?.length > 0 && (
            <Card>
              <CardHeader><CardTitle>What to study</CardTitle></CardHeader>
              <CardContent className="space-y-4">
                {data.learningTopics.map((t) => (
                  <div key={t.skill}>
                    <h4 className="text-sm font-semibold">{t.skill}</h4>
                    <ul className="mt-1 list-disc space-y-0.5 pl-5 text-sm text-muted-foreground">
                      {t.topics.map((topic) => <li key={topic}>{topic}</li>)}
                    </ul>
                  </div>
                ))}
              </CardContent>
            </Card>
          )}
          {data.roadmap?.length > 0 && (
            <Card>
              <CardHeader><CardTitle className="flex items-center gap-2"><Route className="size-5 text-primary" aria-hidden="true" /> Learning roadmap</CardTitle></CardHeader>
              <CardContent>
                <ol className="space-y-4">
                  {data.roadmap.map((s) => (
                    <li key={s.step} className="flex gap-3">
                      <span className="flex size-7 shrink-0 items-center justify-center rounded-full bg-primary text-sm font-bold text-primary-foreground">{s.step}</span>
                      <div>
                        <p className="font-semibold">{s.title}</p>
                        <p className="text-sm text-muted-foreground">{s.description}</p>
                      </div>
                    </li>
                  ))}
                </ol>
              </CardContent>
            </Card>
          )}
        </div>
      ) : null}
    </div>
  )
}
