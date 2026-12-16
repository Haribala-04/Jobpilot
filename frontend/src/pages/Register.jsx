import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import AuthShell from '@/components/common/AuthShell'
import FormField from '@/components/common/FormField'
import PasswordInput from '@/components/common/PasswordInput'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { useAuth } from '@/hooks/useAuth'
import { useToast } from '@/hooks/useToast'
import { parseError } from '@/utils/errors'
import { homePath } from '@/utils/paths'

export default function Register() {
  const { register } = useAuth()
  const toast = useToast()
  const navigate = useNavigate()
  const [form, setForm] = useState({ fullName: '', email: '', password: '' })
  const [errors, setErrors] = useState({})
  const [formError, setFormError] = useState('')
  const [busy, setBusy] = useState(false)

  const submit = async (e) => {
    e.preventDefault()
    const local = {}
    if (form.password.length < 8) local.password = 'Use at least 8 characters.'
    if (Object.keys(local).length) return setErrors(local)
    setBusy(true)
    setErrors({})
    setFormError('')
    try {
      const user = await register(form)
      toast.success('Account created. Add your resume or profile to start matching.')
      navigate(homePath(user), { replace: true })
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
      title="Create your account"
      subtitle="Free to use. Takes less than a minute."
      footer={
        <>
          Already have an account?{' '}
          <Link to="/login" className="font-semibold text-primary hover:underline">
            Log in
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
        <FormField label="Full name" error={errors.fullName}>
          {(p) => <Input {...p} autoComplete="name" required value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} />}
        </FormField>
        <FormField label="Email" error={errors.email}>
          {(p) => <Input {...p} type="email" autoComplete="email" required value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />}
        </FormField>
        <FormField label="Password" error={errors.password} hint="At least 8 characters.">
          {(p) => <PasswordInput {...p} autoComplete="new-password" required value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} />}
        </FormField>
        <Button type="submit" size="lg" className="w-full" disabled={busy}>
          {busy ? 'Creating account...' : 'Create account'}
        </Button>
      </form>
    </AuthShell>
  )
}
