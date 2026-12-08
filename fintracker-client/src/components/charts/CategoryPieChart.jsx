import { ResponsiveContainer, PieChart, Pie, Cell, Tooltip, Legend } from 'recharts'

const RADIAN = Math.PI / 180
const renderLabel = ({ cx, cy, midAngle, innerRadius, outerRadius, percent }) => {
  if (percent < 0.05) return null
  const r = innerRadius + (outerRadius - innerRadius) * 0.5
  const x = cx + r * Math.cos(-midAngle * RADIAN)
  const y = cy + r * Math.sin(-midAngle * RADIAN)
  return (
    <text x={x} y={y} fill="white" textAnchor="middle" dominantBaseline="central" fontSize={11} fontWeight={600}>
      {`${(percent * 100).toFixed(0)}%`}
    </text>
  )
}

const CustomTooltip = ({ active, payload }) => {
  if (!active || !payload?.length) return null
  const d = payload[0]
  return (
    <div className="glass-card p-3 text-xs">
      <p className="font-semibold text-slate-100 mb-1">{d.name}</p>
      <p className="text-slate-400">Amount: <span className="text-slate-100 font-medium">₹{Number(d.value).toLocaleString()}</span></p>
      <p className="text-slate-400">Share: <span className="text-slate-100 font-medium">{d.payload.percentage?.toFixed(1)}%</span></p>
    </div>
  )
}

export default function CategoryPieChart({ data = [] }) {
  if (!data.length) return (
    <div className="flex items-center justify-center h-48 text-slate-500 text-sm">No category data</div>
  )

  return (
    <ResponsiveContainer width="100%" height={220}>
      <PieChart>
        <Pie
          data={data}
          dataKey="amount"
          nameKey="categoryName"
          cx="50%"
          cy="50%"
          innerRadius={55}
          outerRadius={90}
          paddingAngle={3}
          labelLine={false}
          label={renderLabel}
        >
          {data.map((entry, i) => (
            <Cell key={i} fill={entry.color || `hsl(${i * 37}, 70%, 55%)`} stroke="transparent" />
          ))}
        </Pie>
        <Tooltip content={<CustomTooltip />} />
        <Legend
          wrapperStyle={{ fontSize: 11, color: '#94a3b8' }}
          formatter={(value) => <span className="text-slate-400">{value}</span>}
        />
      </PieChart>
    </ResponsiveContainer>
  )
}
