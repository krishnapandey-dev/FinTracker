import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { Plus, Target, AlertTriangle } from 'lucide-react'
import toast from 'react-hot-toast'
import Button from '../components/ui/Button'
import Modal from '../components/ui/Modal'
import Input from '../components/ui/Input'
import { budgetService, categoryService } from '../services/categoryService'
import { formatCurrency } from '../utils/formatters'

export default function Budgets() {
  const qc = useQueryClient()
  const [modalOpen, setModalOpen] = useState(false)
  const [categoryId, setCategoryId] = useState('')
  const [limitAmount, setLimitAmount] = useState('')

  const now = new Date()
  const year = now.getFullYear()
  const month = now.getMonth() + 1

  const { data: budgetsData, isLoading } = useQuery({
    queryKey: ['budgets', year, month],
    queryFn: async () => {
      const res = await budgetService.getForMonth(year, month)
      return res.data.data
    },
  })

  const { data: categoriesData } = useQuery({
    queryKey: ['categories-expense'],
    queryFn: async () => {
      const res = await categoryService.getAll('EXPENSE')
      return res.data.data
    },
  })

  const createMutation = useMutation({
    mutationFn: (data) => budgetService.create(data),
    onSuccess: () => {
      qc.invalidateQueries(['budgets'])
      toast.success('Budget created!')
      setModalOpen(false)
      setLimitAmount('')
    },
  })

  const handleCreate = (e) => {
    e.preventDefault()
    if (!categoryId || !limitAmount) return
    createMutation.mutate({
      categoryId,
      type: 'EXPENSE',
      limitAmount: parseFloat(limitAmount),
      year,
      month,
    })
  }

  const budgets = budgetsData || []
  const categories = categoriesData || []

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-slate-100">Monthly Budgets</h1>
          <p className="text-slate-400 text-sm mt-0.5">Budget tracking for {now.toLocaleString('default', { month: 'long' })} {year}</p>
        </div>
        <Button icon={Plus} onClick={() => setModalOpen(true)}>Create Budget</Button>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
        {isLoading ? (
          [...Array(3)].map((_, i) => <div key={i} className="skeleton h-44 w-full" />)
        ) : budgets.length === 0 ? (
          <div className="col-span-full glass-card p-12 text-center text-slate-500">
            No budgets created for this month yet. Set monthly limits to prevent overspending!
          </div>
        ) : (
          budgets.map((b) => (
            <div key={b.budgetId} className="glass-card p-5 relative overflow-hidden">
              {b.isOverBudget && (
                <div className="absolute top-0 left-0 right-0 bg-rose-500/20 text-rose-400 text-xs px-3 py-1 flex items-center gap-1 font-semibold">
                  <AlertTriangle size={12} /> Over budget limit!
                </div>
              )}

              <div className="flex items-center justify-between mt-2 mb-3">
                <div className="flex items-center gap-2">
                  <div className="w-3 h-3 rounded-full" style={{ background: b.category?.color || '#6366f1' }} />
                  <h3 className="font-semibold text-white">{b.category?.name || 'Overall'}</h3>
                </div>
                <span className="text-xs text-slate-400 font-mono">{b.utilizationPercentage.toFixed(0)}%</span>
              </div>

              <div className="space-y-1.5 mb-4">
                <div className="w-full bg-surface-900 rounded-full h-2 overflow-hidden">
                  <div
                    className={`h-full transition-all duration-500 ${b.isOverBudget ? 'bg-rose-500' : 'bg-primary-500'}`}
                    style={{ width: `${Math.min(100, b.utilizationPercentage)}%` }}
                  />
                </div>
                <div className="flex justify-between text-xs text-slate-400">
                  <span>Spent: {formatCurrency(b.spentAmount)}</span>
                  <span>Limit: {formatCurrency(b.limitAmount)}</span>
                </div>
              </div>
            </div>
          ))
        )}
      </div>

      <Modal isOpen={modalOpen} onClose={() => setModalOpen(false)} title="Set Budget">
        <form onSubmit={handleCreate} className="space-y-4">
          <div>
            <label className="block text-sm font-medium text-slate-300 mb-1.5">Category</label>
            <select className="form-input text-sm" value={categoryId} onChange={e => setCategoryId(e.target.value)} required>
              <option value="">Select Category</option>
              {categories.map(c => (
                <option key={c.categoryId} value={c.categoryId}>{c.name}</option>
              ))}
            </select>
          </div>
          <Input
            label="Monthly Limit (₹)"
            type="number"
            placeholder="5000"
            value={limitAmount}
            onChange={e => setLimitAmount(e.target.value)}
            required
          />
          <div className="flex justify-end gap-3 pt-2">
            <Button type="button" variant="ghost" onClick={() => setModalOpen(false)}>Cancel</Button>
            <Button type="submit" loading={createMutation.isPending}>Save Budget</Button>
          </div>
        </form>
      </Modal>
    </div>
  )
}
