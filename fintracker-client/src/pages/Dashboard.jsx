import { useQuery } from '@tanstack/react-query'
import { motion } from 'framer-motion'
import {
  TrendingUp, TrendingDown, Wallet, PiggyBank,
  ArrowUpRight, ArrowDownRight, Plus
} from 'lucide-react'
import { Link } from 'react-router-dom'
import StatCard from '../components/ui/StatCard'
import IncomeExpenseBar from '../components/charts/IncomeExpenseBar'
import CategoryPieChart from '../components/charts/CategoryPieChart'
import { dashboardService } from '../services/categoryService'
import { formatCurrency, formatDate, typeBadgeClass, savingsRate } from '../utils/formatters'
import { useAuth } from '../context/AuthContext'

function SectionCard({ title, children, action }) {
  return (
    <div className="glass-card p-5">
      <div className="flex items-center justify-between mb-4">
        <h3 className="text-sm font-semibold text-slate-300 uppercase tracking-wider">{title}</h3>
        {action}
      </div>
      {children}
    </div>
  )
}

export default function Dashboard() {
  const { user } = useAuth()
  const { data, isLoading } = useQuery({
    queryKey: ['dashboard-summary'],
    queryFn: async () => {
      const res = await dashboardService.getSummary()
      return res.data.data
    },
    refetchOnMount: true,
  })

  const summary = data || {}

  return (
    <div className="space-y-6">
      {/* Welcome */}
      <motion.div initial={{ opacity: 0 }} animate={{ opacity: 1 }} className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-slate-100">
            Welcome back, <span className="gradient-text">{user?.firstName}</span> 👋
          </h1>
          <p className="text-slate-400 text-sm mt-1">Here's your financial overview for this month.</p>
        </div>
        <Link to="/transactions" className="btn-primary text-sm hidden sm:flex">
          <Plus size={15} /> Add Transaction
        </Link>
      </motion.div>

      {/* Stat cards */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard
          title="Monthly Income"
          value={formatCurrency(summary.monthlyIncome)}
          subtitle="This month"
          icon={TrendingUp}
          accent="income"
          loading={isLoading}
        />
        <StatCard
          title="Monthly Expense"
          value={formatCurrency(summary.monthlyExpense)}
          subtitle="This month"
          icon={TrendingDown}
          accent="expense"
          loading={isLoading}
        />
        <StatCard
          title="Net Savings"
          value={formatCurrency(summary.monthlySavings)}
          subtitle={`${savingsRate(summary.monthlyIncome, summary.monthlyExpense)}% savings rate`}
          icon={PiggyBank}
          accent="savings"
          loading={isLoading}
        />
        <StatCard
          title="Total Balance"
          value={formatCurrency(summary.netSavings)}
          subtitle="All time"
          icon={Wallet}
          accent="primary"
          loading={isLoading}
        />
      </div>

      {/* Charts row */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-5">
        <SectionCard title="Income vs Expense — 6 Months" action={null}>
          <div className="lg:col-span-2">
            {isLoading
              ? <div className="skeleton h-60 w-full" />
              : <IncomeExpenseBar data={summary.monthlyTrend || []} />
            }
          </div>
        </SectionCard>

        <div className="lg:col-span-2">
          {/* intentionally empty to let SectionCard take full width on small */}
        </div>

        <SectionCard title="Expense by Category" action={null}>
          {isLoading
            ? <div className="skeleton h-52 w-full" />
            : <CategoryPieChart data={summary.expenseBreakdown || []} />
          }
        </SectionCard>
      </div>

      {/* Charts row 2 — full width bar + pie */}
      <div className="grid grid-cols-1 xl:grid-cols-5 gap-5">
        <div className="xl:col-span-3">
          <SectionCard title="Monthly Trend">
            {isLoading
              ? <div className="skeleton h-60 w-full" />
              : <IncomeExpenseBar data={summary.monthlyTrend || []} />
            }
          </SectionCard>
        </div>

        <div className="xl:col-span-2">
          <SectionCard title="Spending Breakdown">
            {isLoading
              ? <div className="skeleton h-52 w-full" />
              : <CategoryPieChart data={summary.expenseBreakdown || []} />
            }
          </SectionCard>
        </div>
      </div>

      {/* Recent Transactions */}
      <SectionCard
        title="Recent Transactions"
        action={
          <Link to="/transactions" className="text-xs text-primary-400 hover:text-primary-300 transition-colors">
            View all →
          </Link>
        }
      >
        {isLoading ? (
          <div className="space-y-3">
            {[...Array(5)].map((_, i) => (
              <div key={i} className="skeleton h-12 w-full" />
            ))}
          </div>
        ) : (summary.recentTransactions?.length === 0) ? (
          <p className="text-center text-slate-500 py-8">No transactions yet. <Link to="/transactions" className="text-primary-400">Add your first one!</Link></p>
        ) : (
          <div className="space-y-1">
            {(summary.recentTransactions || []).map((txn, i) => (
              <motion.div
                key={txn.transactionId}
                initial={{ opacity: 0, x: -10 }}
                animate={{ opacity: 1, x: 0 }}
                transition={{ delay: i * 0.05 }}
                className="flex items-center gap-3 px-2 py-2.5 rounded-lg hover:bg-surface-700/40 transition-colors"
              >
                {/* Category color dot */}
                <div
                  className="w-2 h-2 rounded-full shrink-0"
                  style={{ background: txn.categoryColor || (txn.type === 'INCOME' ? '#10b981' : '#f43f5e') }}
                />
                <div className="flex-1 min-w-0">
                  <p className="text-sm text-slate-200 truncate">{txn.description || txn.categoryName || txn.type}</p>
                  <p className="text-xs text-slate-500">{formatDate(txn.date)} · {txn.categoryName || '—'}</p>
                </div>
                <span className={`text-sm font-semibold ${txn.type === 'INCOME' ? 'text-income' : 'text-expense'}`}>
                  {txn.type === 'INCOME' ? '+' : '-'}{formatCurrency(txn.amount)}
                </span>
              </motion.div>
            ))}
          </div>
        )}
      </SectionCard>
    </div>
  )
}
