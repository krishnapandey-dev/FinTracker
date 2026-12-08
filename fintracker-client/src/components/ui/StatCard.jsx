import { motion } from 'framer-motion'

const ACCENT_STYLES = {
  primary: 'stat-card-primary',
  income:  'stat-card-income',
  expense: 'stat-card-expense',
  savings: 'stat-card-savings',
}

const VALUE_COLORS = {
  primary: 'text-primary-400',
  income:  'text-income',
  expense: 'text-expense',
  savings: 'text-savings',
}

export default function StatCard({ title, value, subtitle, icon: Icon, accent = 'primary', loading = false }) {
  if (loading) {
    return (
      <div className="stat-card p-5">
        <div className="skeleton h-4 w-24 mb-3" />
        <div className="skeleton h-8 w-32 mb-2" />
        <div className="skeleton h-3 w-20" />
      </div>
    )
  }

  return (
    <motion.div
      className={`stat-card ${ACCENT_STYLES[accent]} p-5`}
      initial={{ opacity: 0, y: 16 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.3 }}
      whileHover={{ y: -2 }}
    >
      <div className="flex items-start justify-between">
        <div className="flex-1">
          <p className="text-xs font-semibold text-slate-400 uppercase tracking-wider mb-1">{title}</p>
          <p className={`text-2xl font-bold ${VALUE_COLORS[accent]} tracking-tight`}>
            {value}
          </p>
          {subtitle && <p className="text-xs text-slate-500 mt-1">{subtitle}</p>}
        </div>
        {Icon && (
          <div className={`w-10 h-10 rounded-xl flex items-center justify-center ${
            accent === 'income'  ? 'bg-income/20 text-income'   :
            accent === 'expense' ? 'bg-expense/20 text-expense' :
            accent === 'savings' ? 'bg-savings/20 text-savings' :
            'bg-primary-500/20 text-primary-400'
          }`}>
            <Icon size={18} />
          </div>
        )}
      </div>
    </motion.div>
  )
}
