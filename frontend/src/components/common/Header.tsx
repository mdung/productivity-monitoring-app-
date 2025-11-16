import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'

const Header = () => {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  return (
    <header style={{ background: '#fff', padding: '15px 30px', boxShadow: '0 2px 4px rgba(0,0,0,0.1)', marginBottom: '20px' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <h1 style={{ margin: 0, fontSize: '24px' }}>Productivity Monitor</h1>
        <nav style={{ display: 'flex', gap: '20px', alignItems: 'center' }}>
          <Link to="/dashboard" style={{ textDecoration: 'none', color: '#333' }}>Dashboard</Link>
          <Link to="/monitoring" style={{ textDecoration: 'none', color: '#333' }}>Monitoring</Link>
          <Link to="/analytics" style={{ textDecoration: 'none', color: '#333' }}>Analytics</Link>
          <Link to="/sessions" style={{ textDecoration: 'none', color: '#333' }}>Sessions</Link>
          <Link to="/settings" style={{ textDecoration: 'none', color: '#333' }}>Settings</Link>
          <span style={{ color: '#666' }}>{user?.username}</span>
          <button onClick={handleLogout} style={{ padding: '8px 16px', background: '#dc3545', color: 'white', border: 'none', borderRadius: '4px', cursor: 'pointer' }}>
            Logout
          </button>
        </nav>
      </div>
    </header>
  )
}

export default Header

