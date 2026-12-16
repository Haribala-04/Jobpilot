import { BrandMark } from './BrandLogo'

export default function LoadingScreen({ label = 'Loading JobPilot' }) {
  return (
    <div className="flex min-h-screen flex-col items-center justify-center gap-5 bg-background" role="status" aria-live="polite">
      <div className="relative">
        <BrandMark size="xl" />
        <span className="absolute -inset-2 animate-ping rounded-[28px] border-2 border-[#2563EB]/30" aria-hidden="true" />
      </div>
      <p className="text-sm font-medium text-muted-foreground">{label}...</p>
    </div>
  )
}
