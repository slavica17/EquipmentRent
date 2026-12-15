import { Outlet } from 'react-router-dom'
import { Camera } from 'lucide-react'
import Sidebar from './Sidebar'
import './AppShell.css'

export default function AppShell() {
  return (
    <div className="shell">
      <header className="shell-header">
        <div className="shell-brand">
          <Camera size={28} />
          <span>Fakultetska oprema</span>
        </div>
        <span className="shell-user">Admin</span>
      </header>

      <div className="shell-body">
        <Sidebar />
        <main className="shell-content">
          <Outlet />
        </main>
      </div>
    </div>
  )
}