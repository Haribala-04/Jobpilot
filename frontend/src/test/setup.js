import '@testing-library/jest-dom/vitest'
import { afterEach, vi } from 'vitest'
import { cleanup } from '@testing-library/react'

afterEach(() => {
  cleanup()
  localStorage.clear()
  document.documentElement.classList.remove('dark')
})

// jsdom has no matchMedia; tests can override `window.__prefersDark`.
window.__prefersDark = false
window.matchMedia = vi.fn().mockImplementation((query) => ({
  matches: query.includes('dark') ? window.__prefersDark : false,
  media: query,
  addEventListener: vi.fn(),
  removeEventListener: vi.fn(),
  addListener: vi.fn(),
  removeListener: vi.fn(),
  dispatchEvent: vi.fn(),
}))
