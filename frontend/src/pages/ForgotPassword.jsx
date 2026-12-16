import { useState } from 'react'
import { Link } from 'react-router-dom'
import { MailCheck } from 'lucide-react'
import AuthShell from '@/components/common/AuthShell'
import FormField from '@/components/common/FormField'
import { Button, buttonVariants } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { forgotPassword } from '@/services/authService'
import { parseError } from '@/utils/errors'

export default function ForgotPassword() {
  const [email, setEmail] = useState('')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [result, setResult] = useState(null)

  const submit = async (e) => {
    e.preventDefault()
    setBusy(true)
    setError('')
    try {
      setResult(await forgotPassword({ email }))
    } catch (err) {
      setError(parseError(err).message)
    } finally {
      setBusy(false)
    }
  }

  return (
    <AuthShell
      title="Reset your password"
      subtitle="Enter your account email and we will start a reset."
      footer={
        <Link to="/login" className="font-semibold text-primary hover:underline">
          Back to log in
        </Link>
      }
    >
      {result ? (
        <div className="space-y-4" role="status">
          <div className="flex items-start gap-3 rounded-xl bg-success-bg p-4 text-sm text-success">
            <MailCheck className="mt-0.5 size-5 shrink-0" aria-hidden="true" />
            <p>{result.message}</p>
          </div>
          {result.resetToken && (
            <div className="rounded-xl border border-warning/40 bg-warning-bg p-4 text-sm">
              <p className="font-semibold text-warning">Development mode</p>
              <p className="mt-1 text-foreground/80">Email sending is not set up, so the reset link is shown here instead.</p>
              <Link to={`/reset-password/${encodeURIComponent(result.resetToken)}`} className={buttonVariants({ className: 'mt-3' })}>
                Open reset link
              </Link>
            </div>
          )}
        </div>
      ) : (
        <form onSubmit={submit} className="space-y-4" noValidate>
          {error && (
            <p role="alert" className="rounded-lg bg-danger-bg px-3 py-2.5 text-sm text-danger">
              {error}
            </p>
          )}
          <FormField label="Email">{(p) => <Input {...p} type="email" required autoComplete="email" value={email} onChange={(e) => setEmail(e.target.value)} />}</FormField>
          <Button type="submit" size="lg" className="w-full" disabled={busy || !email}>
            {busy ? 'Sending...' : 'Send reset link'}
          </Button>
        </form>
      )}
    </AuthShell>
  )
}
