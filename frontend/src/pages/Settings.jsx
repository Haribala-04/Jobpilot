import { useEffect, useState } from 'react'
import { Moon, Monitor, Sun } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Segmented } from '@/components/ui/tabs'
import { Skeleton } from '@/components/ui/skeleton'
import { Switch } from '@/components/ui/switch'
import PageHeader from '@/components/common/PageHeader'
import ErrorState from '@/components/common/ErrorState'
import { useAsync } from '@/hooks/useAsync'
import { useTheme } from '@/hooks/useTheme'
import { useToast } from '@/hooks/useToast'
import { getPreferences, updatePreferences } from '@/services/notificationService'
import { errorMessage } from '@/utils/errors'

const SWITCHES = [
  ['inAppEnabled', 'In-app notifications', 'Show new jobs, matches and reminders inside JobPilot.'],
  ['emailDailyDigest', 'Daily digest preference', 'Remember that you want a daily summary of matching jobs.'],
  ['emailHighMatch', 'High-match job preference', 'Remember that you want to hear about strong matches.'],
  ['emailReminders', 'Reminder preference', 'Remember that you want application and interview reminders.'],
]

export default function Settings() {
  const { theme, setTheme } = useTheme()
  const toast = useToast()
  const { data, loading, error, reload } = useAsync(getPreferences, [])
  const [form, setForm] = useState(null)
  const [saving, setSaving] = useState(false)

  useEffect(() => {
    if (data) setForm(data)
  }, [data])

  const save = async () => {
    setSaving(true)
    try {
      const saved = await updatePreferences({ ...form, theme: theme.toUpperCase() })
      setForm(saved)
      toast.success('Settings saved')
    } catch (err) {
      toast.error(errorMessage(err))
    } finally {
      setSaving(false)
    }
  }

  return (
    <div className="max-w-3xl">
      <PageHeader title="Settings" description="Appearance and notification preferences." />
      <div className="space-y-6">
        <Card>
          <CardHeader>
            <CardTitle>Appearance</CardTitle>
            <CardDescription>Applies immediately and is remembered on this device. System follows your device setting.</CardDescription>
          </CardHeader>
          <CardContent>
            <Segmented
              ariaLabel="Theme"
              value={theme}
              onChange={setTheme}
              options={[
                { value: 'light', label: 'Light', icon: Sun },
                { value: 'dark', label: 'Dark', icon: Moon },
                { value: 'system', label: 'System', icon: Monitor },
              ]}
            />
          </CardContent>
        </Card>

        {error ? (
          <ErrorState message={error} onRetry={reload} />
        ) : loading || !form ? (
          <Skeleton className="h-72 w-full" />
        ) : (
          <Card>
            <CardHeader>
              <CardTitle>Notifications</CardTitle>
              <CardDescription>
                In-app notifications are active. Email delivery is not available yet, so the email options below only save your preference for when it is.
              </CardDescription>
            </CardHeader>
            <CardContent className="space-y-5">
              {SWITCHES.map(([key, label, desc]) => (
                <div key={key} className="flex items-start justify-between gap-4">
                  <div>
                    <label htmlFor={`sw-${key}`} className="text-sm font-semibold">{label}</label>
                    <p className="text-sm text-muted-foreground">{desc}</p>
                  </div>
                  <Switch id={`sw-${key}`} checked={form[key]} onCheckedChange={(v) => setForm((f) => ({ ...f, [key]: v }))} />
                </div>
              ))}
              <div>
                <label htmlFor="threshold" className="text-sm font-semibold">High-match threshold: {form.highMatchThreshold}%</label>
                <p className="mb-2 text-sm text-muted-foreground">Jobs at or above this match percentage are treated as high matches.</p>
                <input
                  id="threshold"
                  type="range"
                  min="50"
                  max="100"
                  step="5"
                  value={form.highMatchThreshold}
                  onChange={(e) => setForm((f) => ({ ...f, highMatchThreshold: Number(e.target.value) }))}
                  className="w-full accent-[var(--primary)]"
                />
              </div>
              <div className="flex justify-end">
                <Button onClick={save} disabled={saving}>{saving ? 'Saving...' : 'Save settings'}</Button>
              </div>
            </CardContent>
          </Card>
        )}
      </div>
    </div>
  )
}
