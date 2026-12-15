import { Navigate, Route, Routes } from 'react-router-dom'
import ProtectedRoute from './routes/ProtectedRoute'
import AppShell from './components/layout/AppShell'
import LoginPage from './pages/LoginPage'
import PlaceholderPage from './pages/PlaceholderPage'
import EquipmentPage from './pages/EquipmentPage'
import EquipmentFormPage from './pages/EquipmentFormPage'

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<LoginPage />} />

      <Route element={<ProtectedRoute><AppShell /></ProtectedRoute>}>
        <Route path="/oprema" element={<EquipmentPage />} />
        <Route path="/oprema/dodaj" element={<EquipmentFormPage />} />
        <Route path="/oprema/:id/izmena" element={<EquipmentFormPage />} />
        <Route path="/iznajmljivanje" element={<PlaceholderPage title="Sva iznajmljivanja" />} />
        <Route path="/kalendar" element={<PlaceholderPage title="Kalendar rezervacija" />} />
        <Route path="/problemi" element={<PlaceholderPage title="Prijavljeni problemi" />} />
        <Route path="/profil" element={<PlaceholderPage title="Moj profil" />} />
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}