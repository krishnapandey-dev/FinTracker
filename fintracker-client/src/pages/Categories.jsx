import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { Plus, Tag, Lock, Trash2 } from 'lucide-react'
import toast from 'react-hot-toast'
import Button from '../components/ui/Button'
import Modal from '../components/ui/Modal'
import Input from '../components/ui/Input'
import { categoryService } from '../services/categoryService'

export default function Categories() {
  const qc = useQueryClient()
  const [modalOpen, setModalOpen] = useState(false)
  const [name, setName] = useState('')
  const [type, setType] = useState('EXPENSE')
  const [color, setColor] = useState('#6366f1')

  const { data, isLoading } = useQuery({
    queryKey: ['categories'],
    queryFn: async () => {
      const res = await categoryService.getAll()
      return res.data.data
    },
  })

  const createMutation = useMutation({
    mutationFn: (data) => categoryService.create(data),
    onSuccess: () => {
      qc.invalidateQueries(['categories'])
      toast.success('Custom category created!')
      setModalOpen(false)
      setName('')
    },
  })

  const deleteMutation = useMutation({
    mutationFn: (id) => categoryService.delete(id),
    onSuccess: () => {
      qc.invalidateQueries(['categories'])
      toast.success('Category deleted')
    },
  })

  const handleCreate = (e) => {
    e.preventDefault()
    if (!name.trim()) return
    createMutation.mutate({ name, type, color, icon: '🏷️' })
  }

  const categories = data || []
  const incomeCats = categories.filter(c => c.type === 'INCOME')
  const expenseCats = categories.filter(c => c.type === 'EXPENSE')

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-slate-100">Categories</h1>
          <p className="text-slate-400 text-sm mt-0.5">Manage transaction categories & colors</p>
        </div>
        <Button icon={Plus} onClick={() => setModalOpen(true)}>New Category</Button>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
        {/* Income Categories */}
        <div className="glass-card p-5">
          <h3 className="text-sm font-semibold text-income uppercase tracking-wider mb-4">Income Categories</h3>
          <div className="space-y-2">
            {incomeCats.map((c) => (
              <div key={c.categoryId} className="flex items-center justify-between p-3 rounded-xl bg-surface-900/60 border border-slate-800">
                <div className="flex items-center gap-3">
                  <div className="w-3 h-3 rounded-full" style={{ background: c.color }} />
                  <span className="text-sm text-slate-200">{c.icon} {c.name}</span>
                </div>
                {c.isDefault ? (
                  <span className="text-xs text-slate-500 flex items-center gap-1"><Lock size={12} /> Default</span>
                ) : (
                  <button onClick={() => deleteMutation.mutate(c.categoryId)} className="btn-icon text-slate-500 hover:text-rose-400">
                    <Trash2 size={14} />
                  </button>
                )}
              </div>
            ))}
          </div>
        </div>

        {/* Expense Categories */}
        <div className="glass-card p-5">
          <h3 className="text-sm font-semibold text-expense uppercase tracking-wider mb-4">Expense Categories</h3>
          <div className="space-y-2">
            {expenseCats.map((c) => (
              <div key={c.categoryId} className="flex items-center justify-between p-3 rounded-xl bg-surface-900/60 border border-slate-800">
                <div className="flex items-center gap-3">
                  <div className="w-3 h-3 rounded-full" style={{ background: c.color }} />
                  <span className="text-sm text-slate-200">{c.icon} {c.name}</span>
                </div>
                {c.isDefault ? (
                  <span className="text-xs text-slate-500 flex items-center gap-1"><Lock size={12} /> Default</span>
                ) : (
                  <button onClick={() => deleteMutation.mutate(c.categoryId)} className="btn-icon text-slate-500 hover:text-rose-400">
                    <Trash2 size={14} />
                  </button>
                )}
              </div>
            ))}
          </div>
        </div>
      </div>

      <Modal isOpen={modalOpen} onClose={() => setModalOpen(false)} title="Create Category">
        <form onSubmit={handleCreate} className="space-y-4">
          <Input label="Category Name" value={name} onChange={e => setName(e.target.value)} placeholder="e.g. Subscriptions" required />
          <div>
            <label className="block text-sm font-medium text-slate-300 mb-1.5">Type</label>
            <select className="form-input text-sm" value={type} onChange={e => setType(e.target.value)}>
              <option value="EXPENSE">Expense</option>
              <option value="INCOME">Income</option>
            </select>
          </div>
          <div>
            <label className="block text-sm font-medium text-slate-300 mb-1.5">Color</label>
            <input type="color" value={color} onChange={e => setColor(e.target.value)} className="w-full h-10 rounded-xl bg-surface-900 cursor-pointer p-1" />
          </div>
          <div className="flex justify-end gap-3 pt-2">
            <Button type="button" variant="ghost" onClick={() => setModalOpen(false)}>Cancel</Button>
            <Button type="submit" loading={createMutation.isPending}>Save</Button>
          </div>
        </form>
      </Modal>
    </div>
  )
}
