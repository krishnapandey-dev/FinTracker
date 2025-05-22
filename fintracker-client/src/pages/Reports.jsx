import { useState } from 'react'
import { Download, FileText } from 'lucide-react'
import toast from 'react-hot-toast'
import Button from '../components/ui/Button'
import Input from '../components/ui/Input'
import { reportService } from '../services/categoryService'

export default function Reports() {
  const today = new Date().toISOString().split('T')[0]
  const firstDay = new Date(new Date().getFullYear(), new Date().getMonth(), 1).toISOString().split('T')[0]

  const [startDate, setStartDate] = useState(firstDay)
  const [endDate, setEndDate] = useState(today)
  const [loading, setLoading] = useState(false)

  const handleExport = async () => {
    setLoading(true)
    try {
      const res = await reportService.exportCsv(startDate, endDate)
      const url = window.URL.createObjectURL(new Blob([res.data]))
      const link = document.createElement('a')
      link.href = url
      link.setAttribute('download', `fintracker-report-${startDate}-to-${endDate}.csv`)
      document.body.appendChild(link)
      link.click()
      link.remove()
      toast.success('CSV Report downloaded!')
    } catch (err) {
      toast.error('Failed to generate report')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-100">Reports & Exports</h1>
        <p className="text-slate-400 text-sm mt-0.5">Export transaction history for accounting or spreadsheets</p>
      </div>

      <div className="glass-card p-6 max-w-xl space-y-5">
        <div className="flex items-center gap-3 text-primary-400 font-semibold text-lg border-b border-slate-700/50 pb-4">
          <FileText size={20} /> CSV Transaction Export
        </div>

        <div className="grid grid-cols-2 gap-4">
          <Input label="Start Date" type="date" value={startDate} onChange={e => setStartDate(e.target.value)} />
          <Input label="End Date" type="date" value={endDate} onChange={e => setEndDate(e.target.value)} />
        </div>

        <Button icon={Download} loading={loading} onClick={handleExport} className="w-full">
          Download CSV Report
        </Button>
      </div>
    </div>
  )
}
