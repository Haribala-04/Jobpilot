import { useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import AuthShell from '@/components/common/AuthShell'
import FormField from '@/components/common/FormField'
import PasswordInput from '@/components/common/PasswordInput'
import { Button } from '@/components/ui/button'
import { resetPassword } from '@/services/authService'
import { useToast } from '@/hooks/useToast'
import { parseError } from '@/utils/errors'

export default function ResetPassword() {
  const { token } = useParams()
  const navigate = useNavigate()
  const toast = useToast()
  const [password, setPassword] = useState('')
  const [confirm, setConfirm] = useState('')
  const [errors, setErrors] = useState({})
  const [formError, setFormError] = useState('')
  const [busy, setBusy] = useState(false)

  const submit = async (e) => {
    e.preventDefault()
    const local = {}
    if (password.length < 8) local.newPassword = 'Use at least 8 characters.'
    if (password !== confirm) local.confirm = 'Passwords do not match.'
    setErrors(local)
    if (Object.keys(local).length) return
    setBusy(true)
    setFormError('')
    try {
      await resetPassword({ token, newPassword: password })
      toast.success('Password updated. Log in with your new password.')
      navigate('/login', { replace: true })
    } catch (err) {
      const { message, fieldErrors } = parseError(err)
      setErrors(fieldErrors)
      setFormError(message)
    } finally {
      setBusy(false)
    }
  }

  return (
    <AuthShell
      title="Choose a new password"
      footer={
        <Link to="/login" className="font-semibold text-primary hover:underline">
          Back to log in
        </Link>
      }
    >
      <form onSubmit={submit} className="space-y-4" noValidate>
        {formError && (
          <p role="alert" className="rounded-lg bg-danger-bg px-3 py-2.5 text-sm text-danger">
            {formError}
          </p>
        )}
        <FormField label="New password" error={errors.newPassword} hint="At least 8 characters.">
          {(p) => <PasswordInput {...p} autoComplete="new-password" value={password} onChange={(e) => setPassword(e.target.value)} />}
        </FormField>
        <FormField label="Confirm new password" error={errors.confirm}>
          {(p) => <PasswordInput {...p} autoComplete="new-password" value={confirm} onChange={(e) => setConfirm(e.target.value)} />}
        </FormField>
        <Button type="submit" size="lg" className="w-full" disabled={busy}>
          {busy ? 'Saving...' : 'Update password'}
        </Button>
      </form>
    </AuthShell>
  )
}
