import { Menu, Bell } from 'lucide-react'
import { useLocation } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'

const PAGE_TITLES = {
  '/dashboard':    'Dashboard',
  '/transactions': 'Transactions',
  '/categories':   'Categories',
  '/budgets':      'Budgets',
  '/reports':      'Reports',
  '/settings':     'Settings',
}

export default function Topbar({ onMenuClick }) {
  const { pathname } = useLocation()
  const { user } = useAuth()
  const title = PAGE_TITLES[pathname] || 'FinTracker'

  return (
    <header className="h-16 bg-surface-800/80 backdrop-blur-sm border-b border-slate-700/50 flex items-center px-4 lg:px-6 gap-4 shrink-0">
      {/* Mobile hamburger */}
      <button
        onClick={onMenuClick}
        className="btn-icon text-slate-400 hover:text-slate-100 hover:bg-surface-700 lg:hidden"
      >
        <Menu size={20} />
      </button>

      {/* Page title */}
      <div className="flex-1">
        <h2 className="text-lg font-semibold text-slate-100">{title}</h2>
      </div>

      {/* Right side */}
      <div className="flex items-center gap-2">
        <button className="btn-icon text-slate-400 hover:text-slate-100 hover:bg-surface-700 relative">
          <Bell size={18} />
        </button>
        <div className="w-8 h-8 rounded-full bg-gradient-primary flex items-center justify-center text-white text-xs font-bold cursor-pointer">
          {user?.firstName?.[0]}{user?.lastName?.[0]}
        </div>
      </div>
    </header>
  )
}
