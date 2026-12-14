import { useAuth } from '../context/AuthContext'

export default function EquipmentPage() {
  const { user, logout } = useAuth()
  return (
    <div style={{ padding: 48 }}>
      <h1>Oprema</h1>
      <p>Prijavljeni ste kao {user.firstName} {user.lastName}.</p>
      <button className="btn btn-primary" onClick={logout}>Odjava</button>
    </div>
  )
}
