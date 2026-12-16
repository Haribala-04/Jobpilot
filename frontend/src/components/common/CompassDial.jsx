/**
 * Decorative compass instrument for the landing hero. The needle settles once on load
 * (disabled automatically for reduced-motion users via the global media query).
 */
export default function CompassDial({ className, bearing = 42 }) {
  const ticks = Array.from({ length: 72 }, (_, i) => i * 5)
  return (
    <svg viewBox="0 0 480 480" className={className} role="img" aria-label="Illustration of a compass needle pointing towards a match">
      <defs>
        <radialGradient id="dial-glow" cx="50%" cy="50%" r="50%">
          <stop offset="0%" stopColor="#2563EB" stopOpacity="0.16" />
          <stop offset="100%" stopColor="#2563EB" stopOpacity="0" />
        </radialGradient>
      </defs>
      <circle cx="240" cy="240" r="232" fill="url(#dial-glow)" />
      <circle cx="240" cy="240" r="206" fill="var(--card)" stroke="var(--border)" strokeWidth="2" />
      <circle cx="240" cy="240" r="150" fill="none" stroke="var(--border)" strokeWidth="1.5" strokeDasharray="2 7" />
      <circle cx="240" cy="240" r="96" fill="none" stroke="var(--border)" strokeWidth="1.5" />
      {ticks.map((deg) => {
        const major = deg % 90 === 0
        const mid = deg % 30 === 0
        const len = major ? 22 : mid ? 14 : 7
        return (
          <line
            key={deg}
            x1="240"
            y1={240 - 206 + 6}
            x2="240"
            y2={240 - 206 + 6 + len}
            stroke={major ? 'var(--primary)' : 'var(--muted-foreground)'}
            strokeOpacity={major ? 1 : 0.55}
            strokeWidth={major ? 3 : 1.5}
            strokeLinecap="round"
            transform={`rotate(${deg} 240 240)`}
          />
        )
      })}
      <g transform={`rotate(${bearing} 240 240)`}>
        <g className="needle-settle">
          <path d="M240 64 L262 240 L218 240 Z" fill="#2563EB" />
          <path d="M240 416 L262 240 L218 240 Z" fill="var(--muted-foreground)" fillOpacity="0.35" />
          <circle cx="240" cy="240" r="13" fill="var(--card)" stroke="#2563EB" strokeWidth="5" />
        </g>
      </g>
    </svg>
  )
}
