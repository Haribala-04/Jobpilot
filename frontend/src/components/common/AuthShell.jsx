import { Link } from 'react-router-dom'
import { Compass, FileText, ShieldCheck, Target } from 'lucide-react'
import BrandLogo from './BrandLogo'
import ThemeToggle from '@/components/theme/ThemeToggle'

const POINTS = [
  { icon: FileText, text: 'Upload your resume and review what was found.' },
  { icon: ShieldCheck, text: 'See which jobs come from official sources.' },
  { icon: Target, text: 'Understand every match score, skill by skill.' },
]

export default function AuthShell({ title, subtitle, children, footer }) {
  return (
    <div className="grid min-h-screen lg:grid-cols-[minmax(0,5fr)_minmax(0,6fr)]">
      <aside className="relative hidden overflow-hidden bg-[#0B1220] p-10 text-white lg:flex lg:flex-col lg:justify-between">
        <Compass className="pointer-events-none absolute -bottom-24 -right-24 size-[26rem] text-[#2563EB]/20" strokeWidth={0.8} aria-hidden="true" />
        <Link to="/" aria-label="JobPilot home" className="relative">
          <BrandLogo wordmarkClassName="text-white" />
        </Link>
        <div className="relative max-w-sm">
          <h2 className="text-4xl font-bold leading-[1.1]">Your next role, found in the right place.</h2>
          <ul className="mt-8 space-y-4">
            {POINTS.map(({ icon: Icon, text }) => (
              <li key={text} className="flex items-start gap-3 text-[15px] text-slate-300">
                <span className="mt-0.5 flex size-8 shrink-0 items-center justify-center rounded-lg bg-[#2563EB]/20 text-[#60A5FA]">
                  <Icon className="size-4" aria-hidden="true" />
                </span>
                {text}
              </li>
            ))}
          </ul>
        </div>
        <p className="relative text-sm text-slate-400">Your skills. Your opportunities. One destination.</p>
      </aside>

      <div className="flex flex-col bg-background">
        <div className="flex items-center justify-between p-4 sm:p-6">
          <Link to="/" className="lg:invisible" aria-label="JobPilot home">
            <BrandLogo size="sm" />
          </Link>
          <ThemeToggle />
        </div>
        <main className="flex flex-1 items-center justify-center px-4 pb-12 sm:px-6">
          <div className="w-full max-w-md">
            <h1 className="text-3xl font-bold">{title}</h1>
            {subtitle && <p className="mt-2 text-muted-foreground">{subtitle}</p>}
            <div className="mt-8">{children}</div>
            {footer && <div className="mt-6 text-center text-sm text-muted-foreground">{footer}</div>}
          </div>
        </main>
      </div>
    </div>
  )
}
