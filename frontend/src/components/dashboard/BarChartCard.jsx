import { Bar, BarChart, CartesianGrid, Cell, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'

const COLORS = ['var(--chart-1)', 'var(--chart-2)', 'var(--chart-3)', 'var(--chart-4)', 'var(--chart-5)']

/** Themed bar chart. data: [{ name, value }]. Colours come from CSS variables so light/dark both work. */
export default function SimpleBarChart({ data, horizontal = false, height = 240, multicolor = false, valueLabel = 'Count' }) {
  const axis = { fill: 'var(--chart-text)', fontSize: 12 }
  return (
    <div style={{ width: '100%', height }} role="img" aria-label={`Bar chart: ${data.map((d) => `${d.name} ${d.value}`).join(', ')}`}>
      <ResponsiveContainer>
        <BarChart data={data} layout={horizontal ? 'vertical' : 'horizontal'} margin={{ top: 4, right: 12, left: horizontal ? 8 : -16, bottom: 0 }}>
          <CartesianGrid stroke="var(--chart-grid)" strokeDasharray="3 3" horizontal={!horizontal} vertical={horizontal} />
          {horizontal ? (
            <>
              <XAxis type="number" tick={axis} allowDecimals={false} stroke="var(--chart-grid)" />
              <YAxis type="category" dataKey="name" tick={axis} width={96} stroke="var(--chart-grid)" />
            </>
          ) : (
            <>
              <XAxis dataKey="name" tick={axis} stroke="var(--chart-grid)" interval={0} />
              <YAxis tick={axis} allowDecimals={false} stroke="var(--chart-grid)" />
            </>
          )}
          <Tooltip
            cursor={{ fill: 'var(--muted)' }}
            contentStyle={{ background: 'var(--card)', border: '1px solid var(--border)', borderRadius: 10, color: 'var(--foreground)' }}
            labelStyle={{ color: 'var(--foreground)' }}
            formatter={(v) => [v, valueLabel]}
          />
          <Bar dataKey="value" radius={[6, 6, 6, 6]} fill="var(--chart-1)" maxBarSize={36}>
            {multicolor && data.map((d, i) => <Cell key={d.name} fill={COLORS[i % COLORS.length]} />)}
          </Bar>
        </BarChart>
      </ResponsiveContainer>
    </div>
  )
}
