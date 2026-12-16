import JobCard from './JobCard'
import { Skeleton } from '@/components/ui/skeleton'

export function JobListSkeleton({ count = 3 }) {
  return (
    <div className="space-y-4" aria-busy="true" aria-label="Loading jobs">
      {Array.from({ length: count }).map((_, i) => (
        <Skeleton key={i} className="h-44 w-full rounded-[14px]" />
      ))}
    </div>
  )
}

export default function JobList({ jobs, onToggleSave, savingId, compareIds, onToggleCompare }) {
  return (
    <div className="space-y-4">
      {jobs.map((job) => (
        <JobCard
          key={job.id}
          job={job}
          onToggleSave={onToggleSave}
          savingId={savingId}
          compareSelected={compareIds?.includes(job.id)}
          onToggleCompare={onToggleCompare}
        />
      ))}
    </div>
  )
}
