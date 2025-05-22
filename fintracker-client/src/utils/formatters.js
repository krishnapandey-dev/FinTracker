import { format, parseISO } from 'date-fns'

/**
 * Format a number as Indian Rupee currency.
 */
export function formatCurrency(amount, options = {}) {
  const num = typeof amount === 'string' ? parseFloat(amount) : (amount ?? 0)
  return new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    maximumFractionDigits: 0,
    ...options,
  }).format(num)
}

/**
 * Format a date string or Date object.
 */
export function formatDate(date, fmt = 'dd MMM yyyy') {
  if (!date) return ''
  try {
    const d = typeof date === 'string' ? parseISO(date) : date
    return format(d, fmt)
  } catch {
    return String(date)
  }
}

/**
 * Format today's date as yyyy-MM-dd for form defaults.
 */
export function todayIso() {
  return format(new Date(), 'yyyy-MM-dd')
}

/**
 * Get badge class by transaction type.
 */
export function typeBadgeClass(type) {
  switch (type?.toUpperCase()) {
    case 'INCOME':   return 'badge-income'
    case 'EXPENSE':  return 'badge-expense'
    case 'TRANSFER': return 'badge-transfer'
    default:         return 'badge bg-slate-700/50 text-slate-400'
  }
}

/**
 * Calculate savings rate as percentage.
 */
export function savingsRate(income, expense) {
  if (!income || income <= 0) return 0
  return Math.max(0, Math.round(((income - expense) / income) * 100))
}
