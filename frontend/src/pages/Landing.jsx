import { Link } from 'react-router-dom'
import {
  ArrowRight, BadgeCheck, Briefcase, CircleCheck, CircleX, FileText, Kanban, Lock, Menu, ScanSearch,
  ShieldCheck, Sparkles, Target, Telescope, UserCheck, X,
} from 'lucide-react'
import { useState } from 'react'
import BrandLogo from '@/components/common/BrandLogo'
import CompassDial from '@/components/common/CompassDial'
import MatchBadge from '@/components/common/MatchBadge'
import VerificationBadge from '@/components/common/VerificationBadge'
import { VERIFICATION_META } from '@/utils/verification'
import ThemeToggle from '@/components/theme/ThemeToggle'
import { Badge } from '@/components/ui/badge'
import { Progress } from '@/components/ui/progress'
import { buttonVariants } from '@/components/ui/button'
import { useAuth } from '@/hooks/useAuth'
import { APPLICATION_STATUSES } from '@/utils/constants'
import { statusLabel } from '@/utils/format'
import { homePath } from '@/utils/paths'
import { cn } from '@/utils/cn'

const container = 'mx-auto w-full max-w-6xl px-4 sm:px-6'

function Illustrative({ children = 'Illustration with sample content' }) {
  return <p className="mt-3 text-xs text-muted-foreground">{children}</p>
}

function Feature({ id, icon: Icon, title, children, visual, flip, tone }) {
  return (
    <section id={id} className={cn('py-16 sm:py-24', tone === 'muted' && 'bg-muted/50')}>
      <div className={cn(container, 'grid items-center gap-10 lg:grid-cols-2 lg:gap-16')}>
        <div className={cn(flip && 'lg:order-2')}>
          <span className="mb-4 flex size-11 items-center justify-center rounded-xl bg-accent text-accent-foreground">
            <Icon className="size-5" aria-hidden="true" />
          </span>
          <h2 className="text-3xl font-bold sm:text-4xl">{title}</h2>
          <div className="mt-4 max-w-lg space-y-3 text-lg leading-relaxed text-muted-foreground">{children}</div>
        </div>
        <div className={cn(flip && 'lg:order-1')}>{visual}</div>
      </div>
    </section>
  )
}

const WEIGHTS = [
  ['Required skills', 40, 0.85],
  ['Role relevance', 15, 0.7],
  ['Preferred skills', 10, 0.5],
  ['Experience', 10, 1],
  ['Location', 10, 1],
  ['Education', 5, 1],
  ['Work mode', 5, 1],
  ['Salary', 5, 0.5],
]

export default function Landing() {
  const { isAuthenticated, user } = useAuth()
  const [menu, setMenu] = useState(false)
  const cta = isAuthenticated ? { to: homePath(user), label: 'Open dashboard' } : { to: '/register', label: 'Get started' }
  const links = [
    ['#how-it-works', 'How it works'],
    ['#features', 'Features'],
    ['#why', 'Why JobPilot'],
  ]

  return (
    <div className="min-h-screen bg-background text-foreground">
      <header className="sticky top-0 z-40 border-b bg-background/85 backdrop-blur">
        <div className={cn(container, 'flex h-16 items-center justify-between gap-4')}>
          <Link to="/" aria-label="JobPilot home"><BrandLogo size="sm" /></Link>
          <nav aria-label="Primary" className="hidden items-center gap-7 md:flex">
            {links.map(([href, label]) => (
              <a key={href} href={href} className="text-sm font-medium text-muted-foreground hover:text-foreground">{label}</a>
            ))}
          </nav>
          <div className="flex items-center gap-2">
            <ThemeToggle />
            {!isAuthenticated && <Link to="/login" className={cn(buttonVariants({ variant: 'ghost' }), 'hidden sm:inline-flex')}>Log in</Link>}
            <Link to={cta.to} className={cn(buttonVariants(), 'hidden sm:inline-flex')}>{cta.label}</Link>
            <button type="button" className="inline-flex size-10 items-center justify-center rounded-lg hover:bg-muted md:hidden" onClick={() => setMenu((m) => !m)} aria-expanded={menu} aria-label={menu ? 'Close menu' : 'Open menu'}>
              {menu ? <X className="size-5" /> : <Menu className="size-5" />}
            </button>
          </div>
        </div>
        {menu && (
          <nav aria-label="Mobile" className="space-y-1 border-t px-4 py-3 md:hidden">
            {links.map(([href, label]) => (
              <a key={href} href={href} onClick={() => setMenu(false)} className="block rounded-lg px-3 py-2.5 text-sm font-medium hover:bg-muted">{label}</a>
            ))}
            {!isAuthenticated && <Link to="/login" className="block rounded-lg px-3 py-2.5 text-sm font-medium hover:bg-muted">Log in</Link>}
            <Link to={cta.to} className={cn(buttonVariants(), 'mt-2 w-full')}>{cta.label}</Link>
          </nav>
        )}
      </header>

      <main>
        {/* Hero */}
        <section className="relative overflow-hidden">
          <div className={cn(container, 'grid items-center gap-10 py-14 sm:py-20 lg:grid-cols-[minmax(0,1.05fr)_minmax(0,1fr)] lg:py-24')}>
            <div>
              <h1 className="text-5xl font-extrabold leading-[1.04] sm:text-6xl">
                Stop Searching.
                <br />
                Start Discovering.
              </h1>
              <p className="mt-6 max-w-xl text-lg leading-relaxed text-muted-foreground sm:text-xl">
                Your personal AI-powered job discovery assistant. Find opportunities that match your skills, directly from company career portals.
              </p>
              <div className="mt-8 flex flex-wrap gap-3">
                <Link to={cta.to} className={buttonVariants({ size: 'lg' })}>
                  {isAuthenticated ? cta.label : 'Get Started'} <ArrowRight aria-hidden="true" />
                </Link>
                <a href="#features" className={buttonVariants({ size: 'lg', variant: 'outline' })}>Explore Features</a>
              </div>
              <p className="mt-5 text-sm text-muted-foreground">Free to use. Jobs come only from official company sources.</p>
            </div>

            <div className="relative mx-auto w-full max-w-md lg:max-w-none">
              <CompassDial className="w-full" />
              <div className="absolute -bottom-2 left-0 w-[78%] rounded-2xl border bg-card p-4 shadow-xl sm:left-2 sm:p-5">
                <div className="flex items-start justify-between gap-3">
                  <div>
                    <p className="font-display text-base font-semibold">Backend Developer</p>
                    <p className="text-sm text-muted-foreground">Example Company</p>
                  </div>
                  <MatchBadge percent={86} size={52} />
                </div>
                <ul className="mt-3 flex flex-wrap gap-1.5" aria-label="Example skills">
                  <li><Badge variant="success"><CircleCheck aria-hidden="true" /> Java</Badge></li>
                  <li><Badge variant="success"><CircleCheck aria-hidden="true" /> SQL</Badge></li>
                  <li><Badge variant="danger"><CircleX aria-hidden="true" /> Docker</Badge></li>
                </ul>
                <p className="mt-3 text-[11px] text-muted-foreground">Illustration. Not a real job.</p>
              </div>
            </div>
          </div>
        </section>

        {/* How it works */}
        <section id="how-it-works" className="border-y bg-muted/50 py-16 sm:py-20">
          <div className={container}>
            <h2 className="max-w-xl text-3xl font-bold sm:text-4xl">From resume to shortlist in four steps</h2>
            <ol className="mt-10 grid gap-6 sm:grid-cols-2 lg:grid-cols-4">
              {[
                [FileText, 'Upload your resume', 'Add a PDF or DOCX. We read the text and list your skills.'],
                [UserCheck, 'Check what we found', 'Correct anything that is wrong. Only what you confirm is used.'],
                [Telescope, 'See matching jobs', 'Jobs from official sources are scored against your skills and eligibility.'],
                [Kanban, 'Track every application', 'Save jobs, set reminders and keep notes as you move forward.'],
              ].map(([Icon, title, text], i) => (
                <li key={title} className="relative">
                  <div className="mb-4 flex items-center gap-3">
                    <span className="flex size-10 items-center justify-center rounded-full bg-primary font-display text-base font-bold text-primary-foreground">{i + 1}</span>
                    <Icon className="size-5 text-muted-foreground" aria-hidden="true" />
                  </div>
                  <h3 className="text-lg font-semibold">{title}</h3>
                  <p className="mt-1.5 text-muted-foreground">{text}</p>
                </li>
              ))}
            </ol>
          </div>
        </section>

        <div id="features" />

        <Feature
          icon={FileText}
          title="Upload your resume once"
          visual={
            <div>
              <div className="rounded-2xl border bg-card p-5 shadow-sm">
                <div className="flex items-center gap-3 rounded-xl border-2 border-dashed p-4">
                  <FileText className="size-8 text-primary" aria-hidden="true" />
                  <div>
                    <p className="font-semibold">your-resume.pdf</p>
                    <p className="text-sm text-muted-foreground">Read in a few seconds</p>
                  </div>
                </div>
                <p className="mb-2 mt-5 text-sm font-semibold">Skills found in your resume</p>
                <ul className="flex flex-wrap gap-1.5">
                  {['Java', 'Spring Boot', 'React', 'MySQL', 'Git'].map((s) => <li key={s}><Badge variant="default">{s}</Badge></li>)}
                </ul>
                <p className="mt-4 text-sm text-muted-foreground">Edit, remove or add before you confirm.</p>
              </div>
              <Illustrative />
            </div>
          }
        >
          <p>JobPilot extracts your contact details, education, skills, projects and experience from PDF and DOCX files.</p>
          <p>You review everything. Nothing is invented, and every version of your resume is kept so you can switch back.</p>
        </Feature>

        <Feature
          id="discover"
          tone="muted"
          flip
          icon={ScanSearch}
          title="Discover jobs that fit"
          visual={
            <div>
              <ul className="space-y-3">
                {[['Frontend Developer', 'Example Company A', 91], ['Data Analyst', 'Example Company B', 74], ['QA Engineer', 'Example Company C', 58]].map(([t, c, m]) => (
                  <li key={t} className="flex items-center justify-between gap-4 rounded-xl border bg-card p-4">
                    <div className="min-w-0">
                      <p className="truncate font-semibold">{t}</p>
                      <p className="truncate text-sm text-muted-foreground">{c}</p>
                    </div>
                    <MatchBadge percent={m} size={48} />
                  </li>
                ))}
              </ul>
              <Illustrative />
            </div>
          }
        >
          <p>Search by title, company, skills, location, experience, graduation year, work mode, salary and match percentage. Sort by newest or best match.</p>
          <p>New openings from the companies you follow show up as notifications.</p>
        </Feature>

        <Feature
          icon={ShieldCheck}
          title="Verified company opportunities"
          visual={
            <div className="rounded-2xl border bg-card p-5 shadow-sm">
              <p className="mb-3 text-sm font-semibold">Every job carries a verification status</p>
              <ul className="space-y-2.5">
                {Object.entries(VERIFICATION_META).map(([status, m]) => (
                  <li key={status} className="flex items-center gap-3">
                    <span className="w-44 shrink-0"><VerificationBadge status={status} /></span>
                    <span className="text-sm text-muted-foreground">{m.hint}</span>
                  </li>
                ))}
              </ul>
            </div>
          }
        >
          <p>Jobs are collected from official applicant tracking systems such as Greenhouse, Lever and Ashby, and each apply link is checked against the company's own career domain or a supported ATS.</p>
          <p>A page that simply loads is not treated as proof. JobPilot confirms the posting still exists at its source and shows you when it last checked.</p>
        </Feature>

        <Feature
          tone="muted"
          flip
          icon={Sparkles}
          title="AI-powered matching you can inspect"
          visual={
            <div className="rounded-2xl border bg-card p-5 shadow-sm">
              <div className="mb-4 flex items-center justify-between">
                <p className="font-semibold">How a score is built</p>
                <Badge variant="default">Weights shown</Badge>
              </div>
              <ul className="space-y-3">
                {WEIGHTS.map(([name, weight, score]) => (
                  <li key={name}>
                    <div className="mb-1 flex justify-between text-[13px]"><span>{name}</span><span className="text-muted-foreground">up to {weight} pts</span></div>
                    <Progress value={score * 100} label={name} />
                  </li>
                ))}
              </ul>
              <Illustrative>Illustration of the default weighting. Scores shown are samples.</Illustrative>
            </div>
          }
        >
          <p>Each match is calculated from a fixed, weighted formula covering skills, role, experience, education, location, work mode and salary. You can always see which factors added points and which skills are missing.</p>
          <p>If you fail a mandatory requirement, such as the graduation batch, the job is flagged and never shown as a strong match. A conversational AI career assistant is planned and will only use your real data.</p>
        </Feature>

        <Feature
          icon={Kanban}
          title="Track every application"
          visual={
            <div className="rounded-2xl border bg-card p-5 shadow-sm">
              <p className="mb-3 text-sm font-semibold">Your pipeline</p>
              <ul className="flex flex-wrap gap-2">
                {APPLICATION_STATUSES.map((s) => (
                  <li key={s}>
                    <Badge variant={s === 'SELECTED' ? 'success' : s === 'REJECTED' ? 'danger' : s === 'INTERVIEW' || s === 'ASSESSMENT' ? 'warning' : s === 'APPLIED' ? 'default' : 'secondary'} className="px-3 py-1 text-[13px]">{statusLabel(s)}</Badge>
                  </li>
                ))}
              </ul>
              <div className="mt-5 rounded-xl bg-muted p-4 text-sm">
                <p className="font-semibold">Interview reminder</p>
                <p className="text-muted-foreground">Set your own reminder and notes on any application.</p>
              </div>
              <Illustrative />
            </div>
          }
        >
          <p>Move each application through Saved, Applied, Assessment, Interview, Selected, Rejected or Withdrawn. Add notes, dates, interview times and reminders, and see the full history.</p>
          <p>You update the status yourself. JobPilot does not claim to know what an employer decided.</p>
        </Feature>

        <Feature
          tone="muted"
          flip
          icon={Target}
          title="Close your skill gap"
          visual={
            <div className="rounded-2xl border bg-card p-5 shadow-sm">
              <p className="mb-2 text-sm font-semibold">You have</p>
              <ul className="flex flex-wrap gap-1.5"><li><Badge variant="success">Java</Badge></li><li><Badge variant="success">SQL</Badge></li><li><Badge variant="success">Git</Badge></li></ul>
              <p className="mb-2 mt-4 text-sm font-semibold">To add</p>
              <ul className="flex flex-wrap gap-1.5"><li><Badge variant="danger">Docker</Badge></li><li><Badge variant="danger">Kubernetes</Badge></li></ul>
              <ol className="mt-5 space-y-2 text-sm">
                <li className="flex gap-2"><span className="font-bold text-primary">1</span> Learn container basics</li>
                <li className="flex gap-2"><span className="font-bold text-primary">2</span> Build and run a small project</li>
                <li className="flex gap-2"><span className="font-bold text-primary">3</span> Add it to your resume</li>
              </ol>
              <Illustrative />
            </div>
          }
        >
          <p>Compare your skills with a single job or with the jobs you match most. See what you already have, what is missing, and what to strengthen.</p>
          <p>Each gap comes with study topics and a short, practical roadmap.</p>
        </Feature>

        {/* Why */}
        <section id="why" className="py-16 sm:py-24">
          <div className={container}>
            <h2 className="max-w-xl text-3xl font-bold sm:text-4xl">Why people choose JobPilot</h2>
            <ul className="mt-10 grid gap-x-10 gap-y-8 sm:grid-cols-2 lg:grid-cols-3">
              {[
                [BadgeCheck, 'Official sources only', 'Jobs and apply links come from company career systems. Nothing is made up.'],
                [Sparkles, 'Scores you can explain', 'See the factors, weights and missing skills behind every match percentage.'],
                [UserCheck, 'You stay in control', 'You confirm what is read from your resume and you set your own application status.'],
                [Briefcase, 'Honest about eligibility', 'Jobs you cannot apply to because of batch or requirements are flagged, not promoted.'],
                [Lock, 'Private by design', 'Your resume and applications are visible only to you.'],
                [Target, 'Built for growth', 'Skill gaps and a learning roadmap turn rejections into a plan.'],
              ].map(([Icon, title, text]) => (
                <li key={title} className="flex gap-4">
                  <span className="flex size-10 shrink-0 items-center justify-center rounded-xl bg-accent text-accent-foreground"><Icon className="size-5" aria-hidden="true" /></span>
                  <div>
                    <h3 className="font-semibold">{title}</h3>
                    <p className="mt-1 text-muted-foreground">{text}</p>
                  </div>
                </li>
              ))}
            </ul>
          </div>
        </section>

        {/* Final CTA */}
        <section className="px-4 pb-16 sm:px-6 sm:pb-24">
          <div className="relative mx-auto max-w-6xl overflow-hidden rounded-3xl bg-[#0B1220] px-6 py-14 text-center text-white sm:py-20">
            <div className="pointer-events-none absolute -right-20 -top-20 opacity-40"><CompassDial className="size-96" bearing={42} /></div>
            <h2 className="relative mx-auto max-w-2xl text-3xl font-bold sm:text-5xl">Point yourself at the right opportunities</h2>
            <p className="relative mx-auto mt-4 max-w-lg text-lg text-slate-300">Create a free account, upload your resume, and see where you fit.</p>
            <div className="relative mt-8 flex flex-wrap justify-center gap-3">
              <Link to={cta.to} className="inline-flex h-12 items-center gap-2 rounded-[10px] bg-[#2563EB] px-6 text-base font-semibold text-white hover:bg-[#1D4ED8]">
                {isAuthenticated ? cta.label : 'Get Started'} <ArrowRight className="size-4" aria-hidden="true" />
              </Link>
              <a href="#features" className="inline-flex h-12 items-center rounded-[10px] border border-white/25 px-6 text-base font-semibold text-white hover:bg-white/10">Explore Features</a>
            </div>
          </div>
        </section>
      </main>

      <footer className="border-t py-10">
        <div className={cn(container, 'flex flex-col items-start justify-between gap-6 sm:flex-row sm:items-center')}>
          <div>
            <BrandLogo size="sm" />
            <p className="mt-2 text-sm text-muted-foreground">Your Skills. Your Opportunities. One Destination.</p>
          </div>
          <nav aria-label="Footer" className="flex flex-wrap gap-x-6 gap-y-2 text-sm">
            {links.map(([href, label]) => <a key={href} href={href} className="text-muted-foreground hover:text-foreground">{label}</a>)}
            <Link to="/login" className="text-muted-foreground hover:text-foreground">Log in</Link>
            <Link to="/register" className="text-muted-foreground hover:text-foreground">Create account</Link>
          </nav>
        </div>
        <p className={cn(container, 'mt-6 text-xs text-muted-foreground')}>&copy; 2026 JobPilot. Portfolio project.</p>
      </footer>
    </div>
  )
}
