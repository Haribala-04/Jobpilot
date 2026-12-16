import { APPLICATION_STATUS_LABELS, WORK_MODES } from './constants'

export function formatDate(value) {
  if (!value) return '-'
  const d = new Date(value)
  if (Number.isNaN(d.getTime())) return '-'
  return d.toLocaleDateString('en-IN', { day: 'numeric', month: 'short', year: 'numeric' })
}

export function formatDateTime(value) {
  if (!value) return '-'
  const d = new Date(value)
  if (Number.isNaN(d.getTime())) return '-'
  return d.toLocaleString('en-IN', { day: 'numeric', month: 'short', year: 'numeric', hour: 'numeric', minute: '2-digit' })
}

export function formatRelative(value, now = Date.now()) {
  if (!value) return '-'
  const t = new Date(value).getTime()
  if (Number.isNaN(t)) return '-'
  const diff = Math.max(0, now - t)
  const minutes = Math.floor(diff / 60000)
  if (minutes < 1) return 'just now'
  if (minutes < 60) return `${minutes} min ago`
  const hours = Math.floor(minutes / 60)
  if (hours < 24) return `${hours} h ago`
  const days = Math.floor(hours / 24)
  if (days < 30) return `${days} d ago`
  return formatDate(value)
}

/** Tone for a match percentage: strong, good, fair or low. */
export function matchTone(percent) {
  if (percent == null) return 'none'
  if (percent >= 75) return 'strong'
  if (percent >= 55) return 'good'
  if (percent >= 35) return 'fair'
  return 'low'
}

export function matchColor(percent) {
  switch (matchTone(percent)) {
    case 'strong': return 'var(--success)'
    case 'good': return 'var(--primary)'
    case 'fair': return 'var(--warning)'
    case 'low': return 'var(--danger)'
    default: return 'var(--muted-foreground)'
  }
}

export function formatSalary(min, max, currency) {
  if (min == null && max == null) return null
  const cur = currency || ''
  const fmt = (n) => new Intl.NumberFormat('en-IN', { maximumFractionDigits: 0 }).format(n)
  if (min != null && max != null) return `${cur} ${fmt(min)} - ${fmt(max)}`.trim()
  return `${cur} ${fmt(min ?? max)}${min != null ? '+' : ''}`.trim()
}

export function experienceLabel(min, max) {
  if (min == null && max == null) return 'Experience not stated'
  if (min != null && max != null && min !== max) return `${min}-${max} years`
  const v = min ?? max
  return v === 0 ? 'Freshers welcome' : `${v}+ years`
}

export function workModeLabel(mode) {
  return WORK_MODES.find((m) => m.value === mode)?.label ?? (mode ? mode : 'Not stated')
}

export function statusLabel(status) {
  return APPLICATION_STATUS_LABELS[status] ?? status
}

export function titleCase(text) {
  if (!text) return ''
  return text
    .toLowerCase()
    .split('_')
    .map((w) => w.charAt(0).toUpperCase() + w.slice(1))
    .join(' ')
}

/** ISO instant -> value for <input type="datetime-local"> in the user's timezone. */
export function toLocalInput(iso) {
  if (!iso) return ''
  const d = new Date(iso)
  if (Number.isNaN(d.getTime())) return ''
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`
}

/** <input type="datetime-local"> value -> ISO instant (or null). */
export function fromLocalInput(value) {
  if (!value) return null
  const d = new Date(value)
  return Number.isNaN(d.getTime()) ? null : d.toISOString()
}

export function splitLines(text) {
  return (text ?? '')
    .split('\n')
    .map((l) => l.trim())
    .filter(Boolean)
}

export function joinLines(list) {
  return (list ?? []).join('\n')
}
