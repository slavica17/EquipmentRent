import { Navigate, Route, Routes } from 'react-router-dom'
import ProtectedRoute from './routes/ProtectedRoute'
import AppShell from './components/layout/AppShell'
import LoginPage from './pages/LoginPage'
import PlaceholderPage from './pages/PlaceholderPage'
import EquipmentPage from './pages/EquipmentPage'
import EquipmentFormPage from './pages/EquipmentFormPage'
import RentalsPage from './pages/RentalsPage'
import RentalDetailsPage from './pages/RentalDetailsPage'
import CalendarPage from './pages/CalendarPage'
import ProfilePage from './pages/ProfilePage'
import IssuesPage from './pages/IssuesPage'
import IssueDetailsPage from './pages/IssueDetailsPage'

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<LoginPage />} />

      <Route element={<ProtectedRoute><AppShell /></ProtectedRoute>}>
        <Route path="/oprema" element={<EquipmentPage />} />
        <Route path="/oprema/dodaj" element={<EquipmentFormPage />} />
        <Route path="/oprema/:id/izmena" element={<EquipmentFormPage />} />
        <Route path="/iznajmljivanje" element={<RentalsPage />} />
        <Route path="/iznajmljivanje/:id" element={<RentalDetailsPage />} />
        <Route path="/kalendar" element={<CalendarPage />} />
        <Route path="/problemi" element={<IssuesPage />} />
        <Route path="/problemi/:id" element={<IssueDetailsPage />} />
        <Route path="/profil" element={<ProfilePage />} />
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}