import { useAuth } from '../context/AuthContext'
import Button from '../components/ui/Button'
import toast from 'react-hot-toast'

export default function Settings() {
  const { user, logout } = useAuth()

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-100">Account Settings</h1>
        <p className="text-slate-400 text-sm mt-0.5">Manage profile & account preferences</p>
      </div>

      <div className="glass-card p-6 max-w-xl space-y-4">
        <h3 className="text-lg font-semibold text-white">Profile Information</h3>
        <div className="space-y-2 text-sm text-slate-300">
          <p><span className="text-slate-500">Name:</span> {user?.firstName} {user?.lastName}</p>
          <p><span className="text-slate-500">Email:</span> {user?.email}</p>
          <p><span className="text-slate-500">Status:</span> <span className="text-emerald-400">Verified</span></p>
        </div>

        <div className="pt-4 border-t border-slate-700/50">
          <Button variant="danger" onClick={logout}>Sign Out</Button>
        </div>
      </div>
    </div>
  )
}
