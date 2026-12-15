import { NavLink } from 'react-router-dom'
import { Calendar, ClipboardList, LogOut, Package, TriangleAlert, UserRound } from 'lucide-react'
import { useAuth } from '../../context/AuthContext'

const NAV_ITEMS = [
  { to: '/oprema', label: 'Oprema', icon: Package },
  { to: '/iznajmljivanje', label: 'Iznajmljivanje', icon: ClipboardList },
  { to: '/kalendar', label: 'Kalendar', icon: Calendar },
  { to: '/problemi', label: 'Problemi', icon: TriangleAlert },
  { to: '/profil', label: 'Profil', icon: UserRound },
]

export default function Sidebar() {
  const { logout } = useAuth()

  return (
    <aside className="sidebar">
      <nav className="sidebar-nav">
        {NAV_ITEMS.map(({ to, label, icon: Icon }) => (
          <NavLink
            key={to}
            to={to}
            className={({ isActive }) => `nav-item ${isActive ? 'nav-item--active' : ''}`}
          >
            <Icon size={24} />
            <span>{label}</span>
          </NavLink>
        ))}
      </nav>

      <button type="button" className="nav-item nav-logout" onClick={logout}>
        <LogOut size={24} />
        <span>Odjava</span>
      </button>
    </aside>
  )
}