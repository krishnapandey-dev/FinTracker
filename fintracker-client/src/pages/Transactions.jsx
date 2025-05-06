import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { motion } from 'framer-motion'
import { Plus, Pencil, Trash2, Search, Filter, Download, ChevronLeft, ChevronRight } from 'lucide-react'
import toast from 'react-hot-toast'
import Button from '../components/ui/Button'
import Modal from '../components/ui/Modal'
import TransactionForm from '../components/transactions/TransactionForm'
import { transactionService } from '../services/transactionService'
import { formatCurrency, formatDate, typeBadgeClass, todayIso } from '../utils/formatters'

export default function Transactions() {
  const qc = useQueryClient()
  const [page, setPage]       = useState(0)
  const [search, setSearch]   = useState('')
  const [typeFilter, setTypeFilter] = useState('')
  const [modalOpen, setModalOpen]   = useState(false)
  const [editItem, setEditItem]     = useState(null)

  const { data, isLoading } = useQuery({
    queryKey: ['transactions', page, typeFilter],
    queryFn: async () => {
      const res = await transactionService.getAll({ page, size: 20, sortBy: 'date', sortDir: 'desc' })
      return res.data.data
    },
  })

  const createMutation = useMutation({
    mutationFn: (d) => transactionService.create(d),
    onSuccess: () => {
      qc.invalidateQueries(['transactions'])
      qc.invalidateQueries(['dashboard-summary'])
      toast.success('Transaction added!')
      setModalOpen(false)
    },
  })

  const updateMutation = useMutation({
    mutationFn: ({ id, data }) => transactionService.update(id, data),
    onSuccess: () => {
      qc.invalidateQueries(['transactions'])
      qc.invalidateQueries(['dashboard-summary'])
      toast.success('Transaction updated!')
      setModalOpen(false)
      setEditItem(null)
    },
  })

  const deleteMutation = useMutation({
    mutationFn: (id) => transactionService.delete(id),
    onSuccess: () => {
      qc.invalidateQueries(['transactions'])
      qc.invalidateQueries(['dashboard-summary'])
      toast.success('Transaction deleted')
    },
  })

  const handleSubmit = (formData) => {
    if (editItem) {
      updateMutation.mutate({ id: editItem.transactionId, data: formData })
    } else {
      createMutation.mutate(formData)
    }
  }

  const openEdit = (txn) => {
    setEditItem(txn)
    setModalOpen(true)
  }

  const openNew = () => {
    setEditItem(null)
    setModalOpen(true)
  }

  const transactions = data?.content || []
  const totalPages = data?.totalPages || 0
  const total = data?.totalElements || 0

  const filtered = transactions.filter((t) => {
    const matchSearch = !search ||
      t.description?.toLowerCase().includes(search.toLowerCase()) ||
      t.category?.name?.toLowerCase().includes(search.toLowerCase())
    const matchType = !typeFilter || t.type === typeFilter
    return matchSearch && matchType
  })

  return (
    <div className="space-y-5">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-slate-100">Transactions</h1>
          <p className="text-slate-400 text-sm mt-0.5">{total} transactions total</p>
        </div>
        <Button icon={Plus} onClick={openNew}>Add Transaction</Button>
      </div>

      {/* Filters */}
      <div className="glass-card p-4 flex flex-col sm:flex-row gap-3">
        <div className="relative flex-1">
          <Search size={15} className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-500" />
          <input
            className="form-input pl-9 py-2 text-sm"
            placeholder="Search transactions..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />
        </div>
        <select
          className="form-input py-2 text-sm w-full sm:w-40"
          value={typeFilter}
          onChange={(e) => setTypeFilter(e.target.value)}
        >
          <option value="">All Types</option>
          <option value="INCOME">Income</option>
          <option value="EXPENSE">Expense</option>
          <option value="TRANSFER">Transfer</option>
        </select>
      </div>

      {/* Table */}
      <div className="glass-card overflow-hidden">
        <div className="overflow-x-auto">
          <table className="data-table">
            <thead>
              <tr>
                <th>Date</th>
                <th>Description</th>
                <th>Category</th>
                <th>Type</th>
                <th className="text-right">Amount</th>
                <th className="text-center">Actions</th>
              </tr>
            </thead>
            <tbody>
              {isLoading ? (
                [...Array(8)].map((_, i) => (
                  <tr key={i}>
                    {[...Array(6)].map((_, j) => (
                      <td key={j}><div className="skeleton h-5 w-full" /></td>
                    ))}
                  </tr>
                ))
              ) : filtered.length === 0 ? (
                <tr>
                  <td colSpan={6} className="text-center py-12 text-slate-500">
                    {search || typeFilter ? 'No matching transactions found.' : 'No transactions yet. Add your first one!'}
                  </td>
                </tr>
              ) : (
                filtered.map((txn, i) => (
                  <motion.tr
                    key={txn.transactionId}
                    initial={{ opacity: 0 }}
                    animate={{ opacity: 1 }}
                    transition={{ delay: i * 0.03 }}
                    className="group"
                  >
                    <td className="text-slate-400 text-xs">{formatDate(txn.date)}</td>
                    <td>
                      <p className="text-slate-100 text-sm">{txn.description || '—'}</p>
                      {txn.notes && <p className="text-xs text-slate-500 truncate max-w-xs">{txn.notes}</p>}
                    </td>
                    <td>
                      {txn.category ? (
                        <span className="flex items-center gap-1.5">
                          <span className="w-2 h-2 rounded-full" style={{ background: txn.category.color }} />
                          <span className="text-sm text-slate-300">{txn.category.name}</span>
                        </span>
                      ) : <span className="text-slate-600 text-sm">—</span>}
                    </td>
                    <td>
                      <span className={typeBadgeClass(txn.type)}>{txn.type}</span>
                    </td>
                    <td className={`text-right font-semibold text-sm ${txn.type === 'INCOME' ? 'text-income' : 'text-expense'}`}>
                      {txn.type === 'INCOME' ? '+' : '-'}{formatCurrency(txn.amount)}
                    </td>
                    <td>
                      <div className="flex items-center justify-center gap-1 opacity-0 group-hover:opacity-100 transition-opacity">
                        <button
                          onClick={() => openEdit(txn)}
                          className="btn-icon text-slate-400 hover:text-primary-400 hover:bg-primary-500/10"
                        >
                          <Pencil size={14} />
                        </button>
                        <button
                          onClick={() => {
                            if (confirm('Delete this transaction?')) deleteMutation.mutate(txn.transactionId)
                          }}
                          className="btn-icon text-slate-400 hover:text-rose-400 hover:bg-rose-500/10"
                        >
                          <Trash2 size={14} />
                        </button>
                      </div>
                    </td>
                  </motion.tr>
                ))
              )}
            </tbody>
          </table>
        </div>

        {/* Pagination */}
        {totalPages > 1 && (
          <div className="flex items-center justify-between px-4 py-3 border-t border-slate-700/50">
            <p className="text-xs text-slate-500">Page {page + 1} of {totalPages}</p>
            <div className="flex gap-2">
              <button disabled={page === 0} onClick={() => setPage(p => p - 1)}
                className="btn-icon text-slate-400 hover:text-slate-100 disabled:opacity-30">
                <ChevronLeft size={16} />
              </button>
              <button disabled={page >= totalPages - 1} onClick={() => setPage(p => p + 1)}
                className="btn-icon text-slate-400 hover:text-slate-100 disabled:opacity-30">
                <ChevronRight size={16} />
              </button>
            </div>
          </div>
        )}
      </div>

      {/* Modal */}
      <Modal
        isOpen={modalOpen}
        onClose={() => { setModalOpen(false); setEditItem(null) }}
        title={editItem ? 'Edit Transaction' : 'Add Transaction'}
      >
        <TransactionForm
          defaultValues={editItem ? {
            type: editItem.type,
            amount: editItem.amount?.toString(),
            date: editItem.date,
            description: editItem.description || '',
            notes: editItem.notes || '',
            categoryId: editItem.category?.categoryId || '',
          } : { date: todayIso(), type: 'EXPENSE' }}
          onSubmit={handleSubmit}
          loading={createMutation.isPending || updateMutation.isPending}
          onCancel={() => { setModalOpen(false); setEditItem(null) }}
        />
      </Modal>
    </div>
  )
}
