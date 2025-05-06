import { useState } from 'react'
import { useNavigate, useSearchParams } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { motion } from 'framer-motion'
import { Lock } from 'lucide-react'
import toast from 'react-hot-toast'
import Input from '../components/ui/Input'
import Button from '../components/ui/Button'
import { authService } from '../services/authService'

export default function ResetPassword() {
  const [searchParams] = useSearchParams()
  const token = searchParams.get('token')
  const navigate = useNavigate()
  const [loading, setLoading] = useState(false)

  const { register, handleSubmit, formState: { errors } } = useForm({
    defaultValues: { password: '' },
  })

  const onSubmit = async (data) => {
    if (!token) {
      toast.error('Invalid token link')
      return
    }
    setLoading(true)
    try {
      await authService.resetPassword(token, data.password)
      toast.success('Password reset successfully! Please sign in.')
      navigate('/login')
    } catch (err) {
      // Handled by api interceptor
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="min-h-screen bg-surface-900 flex items-center justify-center p-4">
      <motion.div
        initial={{ opacity: 0, scale: 0.95 }}
        animate={{ opacity: 1, scale: 1 }}
        className="w-full max-w-md glass-card p-8 text-center"
      >
        <h2 className="text-2xl font-bold text-white mb-2">Set New Password</h2>
        <p className="text-sm text-slate-400 mb-6">Enter your new password below.</p>

        <form onSubmit={handleSubmit(onSubmit)} className="space-y-4 text-left">
          <Input
            label="New Password"
            type="password"
            placeholder="At least 8 characters"
            icon={Lock}
            error={errors.password?.message}
            {...register('password', {
              required: 'Password is required',
              minLength: { value: 8, message: 'Must be at least 8 characters' },
            })}
          />

          <Button type="submit" loading={loading} className="w-full">
            Update Password
          </Button>
        </form>
      </motion.div>
    </div>
  )
}
