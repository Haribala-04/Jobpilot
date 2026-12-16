import { useRef, useState } from 'react'
import { FileUp } from 'lucide-react'
import { Progress } from '@/components/ui/progress'
import { cn } from '@/utils/cn'
import { validateResumeFile } from '@/utils/files'


export default function UploadZone({ onFile, uploading, progress }) {
  const inputRef = useRef(null)
  const [over, setOver] = useState(false)
  const [error, setError] = useState('')

  const handle = (file) => {
    const problem = validateResumeFile(file)
    setError(problem ?? '')
    if (!problem) onFile(file)
  }

  return (
    <div>
      <div
        onDragOver={(e) => {
          e.preventDefault()
          setOver(true)
        }}
        onDragLeave={() => setOver(false)}
        onDrop={(e) => {
          e.preventDefault()
          setOver(false)
          handle(e.dataTransfer.files?.[0])
        }}
        className={cn(
          'flex flex-col items-center rounded-[14px] border-2 border-dashed px-6 py-8 text-center transition-colors',
          over ? 'border-primary bg-accent' : 'border-input bg-card',
        )}
      >
        <span className="mb-3 flex size-12 items-center justify-center rounded-full bg-accent text-accent-foreground">
          <FileUp className="size-6" aria-hidden="true" />
        </span>
        <p className="font-display font-semibold">Drop your resume here</p>
        <p className="mt-1 text-sm text-muted-foreground">PDF or DOCX, up to 5 MB</p>
        <input
          ref={inputRef}
          type="file"
          accept=".pdf,.docx,application/pdf,application/vnd.openxmlformats-officedocument.wordprocessingml.document"
          className="sr-only"
          aria-label="Choose a resume file"
          onChange={(e) => {
            handle(e.target.files?.[0])
            e.target.value = ''
          }}
        />
        <button
          type="button"
          disabled={uploading}
          onClick={() => inputRef.current?.click()}
          className="mt-4 inline-flex h-10 items-center rounded-[10px] bg-primary px-4 text-sm font-semibold text-primary-foreground hover:bg-primary-hover disabled:opacity-50"
        >
          {uploading ? 'Uploading...' : 'Choose file'}
        </button>
        {uploading && <Progress className="mt-4 max-w-xs" value={progress} label="Upload progress" />}
      </div>
      {error && (
        <p role="alert" className="mt-2 text-sm text-danger">
          {error}
        </p>
      )}
    </div>
  )
}
