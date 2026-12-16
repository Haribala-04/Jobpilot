import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import AuthShell from '@/components/common/AuthShell'
import FormField from '@/components/common/FormField'
import PasswordInput from '@/components/common/PasswordInput'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { useAuth } from '@/hooks/useAuth'
import { useToast } from '@/hooks/useToast'
import { parseError } from '@/utils/errors'
import { homePath } from '@/utils/paths'

export default function Login() {
  const { login } = useAuth()
  const toast = useToast()
  const navigate = useNavigate()
  const location = useLocation()
  const [form, setForm] = useState({ email: '', password: '' })
  const [errors, setErrors] = useState({})
  const [formError, setFormError] = useState('')
  const [busy, setBusy] = useState(false)

  const submit = async (e) => {
    e.preventDefault()
    setBusy(true)
    setErrors({})
    setFormError('')
    try {
      const user = await login(form)
      toast.success('Welcome back')
      const from = location.state?.from
      navigate(from && user.role !== 'ADMIN' ? from : homePath(user), { replace: true })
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
      title="Welcome back"
      subtitle="Log in to see your matches and track your applications."
      footer={
        <>
          New to JobPilot?{' '}
          <Link to="/register" className="font-semibold text-primary hover:underline">
            Create an account
          </Link>
        </>
      }
    >
      <form onSubmit={submit} className="space-y-4" noValidate>
        {formError && (
          <p role="alert" className="rounded-lg bg-danger-bg px-3 py-2.5 text-sm text-danger">
            {formError}
          </p>
        )}
        <FormField label="Email" error={errors.email}>
          {(p) => <Input {...p} type="email" autoComplete="email" required value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />}
        </FormField>
        <FormField label="Password" error={errors.password}>
          {(p) => <PasswordInput {...p} autoComplete="current-password" required value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} />}
        </FormField>
        <div className="text-right">
          <Link to="/forgot-password" className="text-sm font-medium text-primary hover:underline">
            Forgot password?
          </Link>
        </div>
        <Button type="submit" size="lg" className="w-full" disabled={busy}>
          {busy ? 'Logging in...' : 'Log in'}
        </Button>
      </form>
    </AuthShell>
  )
}
