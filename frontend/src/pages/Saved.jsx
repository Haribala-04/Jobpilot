import { Link } from 'react-router-dom'
import { Bookmark } from 'lucide-react'
import { buttonVariants } from '@/components/ui/button'
import PageHeader from '@/components/common/PageHeader'
import EmptyState from '@/components/common/EmptyState'
import ErrorState from '@/components/common/ErrorState'
import JobList, { JobListSkeleton } from '@/components/jobs/JobList'
import { useAsync } from '@/hooks/useAsync'
import { useSaveJob } from '@/hooks/useSaveJob'
import { getSavedJobs } from '@/services/jobService'

export default function Saved() {
  const { data, loading, error, reload, setData } = useAsync(getSavedJobs, [])
  const { toggleSave, savingId } = useSaveJob((id) => setData((list) => list.filter((j) => j.id !== id)))

  return (
    <div>
      <PageHeader title="Saved jobs" description="Jobs you bookmarked to come back to." />
      {error ? (
        <ErrorState message={error} onRetry={reload} />
      ) : loading ? (
        <JobListSkeleton />
      ) : data.length === 0 ? (
        <EmptyState
          icon={Bookmark}
          title="No saved jobs yet"
          description="Use the bookmark button on any job to keep it here."
          action={<Link to="/app/jobs" className={buttonVariants()}>Browse jobs</Link>}
        />
      ) : (
        <JobList jobs={data} onToggleSave={toggleSave} savingId={savingId} />
      )}
    </div>
  )
}
