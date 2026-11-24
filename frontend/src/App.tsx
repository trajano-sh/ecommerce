import { Navigate, Route, Routes } from 'react-router-dom'
import Layout from './components/Layout'
import { RequireAdmin, RequireAuth } from './components/RequireAuth'
import LoginPage from './pages/LoginPage'
import ProductsPage from './pages/ProductsPage'
import ExpensesPage from './pages/ExpensePage'
import UsersPage from './pages/UserPage'
import ComingSoonPage from './pages/ComingSoonPage'

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />

      <Route element={<RequireAuth />}>
        <Route element={<Layout />}>
          <Route index element={<Navigate to="/produtos" replace />} />
          <Route path="/produtos" element={<ProductsPage />} />
          <Route path="/despesas" element={<ExpensesPage />} />
          <Route path="/vendas" element={<ComingSoonPage title="Vendas" />} />

          <Route element={<RequireAdmin />}>
            <Route path="/usuarios" element={<UsersPage />} />
          </Route>

          <Route path="*" element={<Navigate to="/produtos" replace />} />
        </Route>
      </Route>
    </Routes>
  )
}