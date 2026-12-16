import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it } from 'vitest'
import { ThemeProvider } from './ThemeContext'
import { useTheme } from '@/hooks/useTheme'

function Probe() {
  const { theme, resolvedTheme, setTheme } = useTheme()
  return (
    <div>
      <p data-testid="state">{`${theme}/${resolvedTheme}`}</p>
      <button onClick={() => setTheme('dark')}>dark</button>
      <button onClick={() => setTheme('light')}>light</button>
      <button onClick={() => setTheme('system')}>system</button>
    </div>
  )
}

describe('ThemeProvider', () => {
  it('defaults to system and follows the OS preference', () => {
    window.__prefersDark = true
    render(<ThemeProvider><Probe /></ThemeProvider>)
    expect(screen.getByTestId('state')).toHaveTextContent('system/dark')
    expect(document.documentElement).toHaveClass('dark')
    window.__prefersDark = false
  })

  it('applies the dark class and persists the choice', async () => {
    render(<ThemeProvider><Probe /></ThemeProvider>)
    await userEvent.click(screen.getByText('dark'))
    expect(document.documentElement).toHaveClass('dark')
    expect(localStorage.getItem('jobpilot-theme')).toBe('dark')
    await userEvent.click(screen.getByText('light'))
    expect(document.documentElement).not.toHaveClass('dark')
    expect(localStorage.getItem('jobpilot-theme')).toBe('light')
  })

  it('restores a saved preference on load', () => {
    localStorage.setItem('jobpilot-theme', 'dark')
    render(<ThemeProvider><Probe /></ThemeProvider>)
    expect(screen.getByTestId('state')).toHaveTextContent('dark/dark')
    expect(document.documentElement).toHaveClass('dark')
  })

  it('ignores an invalid stored value', () => {
    localStorage.setItem('jobpilot-theme', 'purple')
    render(<ThemeProvider><Probe /></ThemeProvider>)
    expect(screen.getByTestId('state')).toHaveTextContent('system/light')
  })

  it('rejects invalid values passed to setTheme', async () => {
    function Bad() {
      const { theme, setTheme } = useTheme()
      return (
        <div>
          <p data-testid="t">{theme}</p>
          <button onClick={() => setTheme('neon')}>bad</button>
        </div>
      )
    }
    render(<ThemeProvider><Bad /></ThemeProvider>)
    await userEvent.click(screen.getByText('bad'))
    expect(screen.getByTestId('t')).toHaveTextContent('system')
  })
})
