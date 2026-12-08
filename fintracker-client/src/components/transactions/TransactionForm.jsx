import { useForm } from 'react-hook-form'
import { useQuery } from '@tanstack/react-query'
import Input from '../ui/Input'
import Button from '../ui/Button'
import { categoryService } from '../../services/categoryService'

export default function TransactionForm({ defaultValues, onSubmit, loading, onCancel }) {
  const { register, handleSubmit, watch, formState: { errors } } = useForm({
    defaultValues: defaultValues || {
      type: 'EXPENSE',
      amount: '',
      date: new Date().toISOString().split('T')[0],
      description: '',
      notes: '',
      categoryId: '',
      recurrence: 'NONE',
    },
  })

  const selectedType = watch('type')

  const { data: categoriesData } = useQuery({
    queryKey: ['categories', selectedType],
    queryFn: async () => {
      const res = await categoryService.getAll(selectedType)
      return res.data.data
    },
  })

  const categories = categoriesData || []

  return (
    <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
      {/* Transaction Type */}
      <div>
        <label className="block text-sm font-medium text-slate-300 mb-1.5">Type</label>
        <div className="grid grid-cols-3 gap-2">
          {['INCOME', 'EXPENSE', 'TRANSFER'].map((type) => (
            <label
              key={type}
              className={`flex items-center justify-center p-2.5 rounded-xl border text-sm font-medium cursor-pointer transition-all ${
                selectedType === type
                  ? type === 'INCOME' ? 'bg-income/20 border-income text-income'
                    : type === 'EXPENSE' ? 'bg-expense/20 border-expense text-expense'
                    : 'bg-primary-500/20 border-primary-500 text-primary-400'
                  : 'bg-surface-900 border-slate-700 text-slate-400 hover:border-slate-600'
              }`}
            >
              <input
                type="radio"
                value={type}
                {...register('type')}
                className="sr-only"
              />
              {type}
            </label>
          ))}
        </div>
      </div>

      {/* Amount & Date */}
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
        <Input
          label="Amount (₹)"
          type="number"
          step="0.01"
          placeholder="0.00"
          error={errors.amount?.message}
          {...register('amount', {
            required: 'Amount is required',
            positive: 'Amount must be greater than 0',
          })}
        />
        <Input
          label="Date"
          type="date"
          error={errors.date?.message}
          {...register('date', { required: 'Date is required' })}
        />
      </div>

      {/* Category */}
      <div>
        <label className="block text-sm font-medium text-slate-300 mb-1.5">Category</label>
        <select
          className="form-input text-sm"
          {...register('categoryId')}
        >
          <option value="">Select Category (Optional)</option>
          {categories.map((c) => (
            <option key={c.categoryId} value={c.categoryId}>
              {c.icon ? `${c.icon} ` : ''}{c.name}
            </option>
          ))}
        </select>
      </div>

      {/* Description */}
      <Input
        label="Description"
        placeholder="e.g., Grocery shopping, Monthly Salary"
        error={errors.description?.message}
        {...register('description', {
          maxLength: { value: 255, message: 'Description too long' },
        })}
      />

      {/* Notes */}
      <div>
        <label className="block text-sm font-medium text-slate-300 mb-1.5">Notes (Optional)</label>
        <textarea
          rows={2}
          className="form-input text-sm"
          placeholder="Additional details..."
          {...register('notes')}
        />
      </div>

      {/* Buttons */}
      <div className="flex justify-end gap-3 pt-3 border-t border-slate-700/50">
        <Button type="button" variant="ghost" onClick={onCancel}>
          Cancel
        </Button>
        <Button type="submit" loading={loading}>
          Save Transaction
        </Button>
      </div>
    </form>
  )
}
