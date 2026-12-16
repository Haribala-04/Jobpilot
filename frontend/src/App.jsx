import { AuthProvider } from '@/context/AuthContext.jsx'
import { ThemeProvider } from '@/context/ThemeContext.jsx'
import { ToastProvider } from '@/context/ToastProvider'
import AppRoutes from '@/routes/AppRoutes'
import { BrowserRouter } from 'react-router-dom'

export default function App() {
  return (
    <ThemeProvider>
      <ToastProvider>
        <AuthProvider>
          <BrowserRouter>
            <AppRoutes />
          </BrowserRouter>
        </AuthProvider>
      </ToastProvider>
    </ThemeProvider>
  )
}
