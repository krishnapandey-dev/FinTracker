import { Link } from 'react-router-dom'
import { motion } from 'framer-motion'
import { TrendingUp, ShieldCheck, PieChart, ArrowRight, Zap, RefreshCw, BarChart2 } from 'lucide-react'

export default function Landing() {
  return (
    <div className="min-h-screen bg-surface-900 text-slate-100 flex flex-col selection:bg-primary-500/30">
      {/* Navigation */}
      <nav className="max-w-7xl mx-auto w-full px-6 py-5 flex items-center justify-between">
        <div className="flex items-center gap-3">
          <div className="w-10 h-10 bg-gradient-primary rounded-xl flex items-center justify-center shadow-glow-sm">
            <TrendingUp className="w-6 h-6 text-white" />
          </div>
          <span className="font-bold text-xl text-white tracking-tight">FinTracker</span>
        </div>
        <div className="flex items-center gap-4">
          <Link to="/login" className="btn-ghost text-sm">Sign In</Link>
          <Link to="/register" className="btn-primary text-sm">Get Started</Link>
        </div>
      </nav>

      {/* Hero */}
      <section className="max-w-5xl mx-auto px-6 pt-16 pb-24 text-center flex-1 flex flex-col items-center justify-center">
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.5 }}
          className="inline-flex items-center gap-2 px-4 py-1.5 rounded-full bg-primary-500/10 border border-primary-500/30 text-primary-400 text-xs font-semibold uppercase tracking-wider mb-6"
        >
          <Zap size={14} /> Modern Financial Analytics
        </motion.div>

        <motion.h1
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.5, delay: 0.1 }}
          className="text-4xl sm:text-6xl font-extrabold tracking-tight leading-tight text-white mb-6"
        >
          Master Your Money with <br />
          <span className="gradient-text">Precision & Elegance</span>
        </motion.h1>

        <motion.p
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.5, delay: 0.2 }}
          className="text-lg sm:text-xl text-slate-400 max-w-2xl mx-auto mb-10"
        >
          Track income, manage expenses, set monthly budgets, and analyze spending habits with interactive charts and real-time insights.
        </motion.p>

        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.5, delay: 0.3 }}
          className="flex flex-col sm:flex-row gap-4"
        >
          <Link to="/register" className="btn-primary text-base px-8 py-3.5 shadow-glow">
            Start Free Today <ArrowRight size={18} />
          </Link>
          <Link to="/login" className="btn-secondary text-base px-8 py-3.5">
            Demo Account
          </Link>
        </motion.div>
      </section>

      {/* Features Grid */}
      <section className="border-t border-slate-800/80 bg-surface-800/50 py-20">
        <div className="max-w-6xl mx-auto px-6 grid grid-cols-1 md:grid-cols-3 gap-8">
          <div className="glass-card p-6">
            <div className="w-12 h-12 rounded-xl bg-income/20 text-income flex items-center justify-center mb-4">
              <PieChart size={24} />
            </div>
            <h3 className="text-lg font-bold text-white mb-2">Category Analytics</h3>
            <p className="text-slate-400 text-sm">Visualize income and expense breakdowns with interactive Recharts diagrams.</p>
          </div>

          <div className="glass-card p-6">
            <div className="w-12 h-12 rounded-xl bg-primary-500/20 text-primary-400 flex items-center justify-center mb-4">
              <BarChart2 size={24} />
            </div>
            <h3 className="text-lg font-bold text-white mb-2">Budget Tracking</h3>
            <p className="text-slate-400 text-sm">Set monthly category limits and get real-time overspending alerts.</p>
          </div>

          <div className="glass-card p-6">
            <div className="w-12 h-12 rounded-xl bg-savings/20 text-savings flex items-center justify-center mb-4">
              <ShieldCheck size={24} />
            </div>
            <h3 className="text-lg font-bold text-white mb-2">Enterprise Security</h3>
            <p className="text-slate-400 text-sm">Protected by JWT access tokens, refresh token rotation, and BCrypt encryption.</p>
          </div>
        </div>
      </section>

      {/* Footer */}
      <footer className="border-t border-slate-800 py-8 text-center text-xs text-slate-500">
        <p>&copy; {new Date().getFullYear()} FinTracker. All rights reserved.</p>
      </footer>
    </div>
  )
}
