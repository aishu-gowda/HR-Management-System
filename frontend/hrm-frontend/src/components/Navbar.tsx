import React from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import './Navbar.css'

const Navbar: React.FC = () => {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  return (
    <nav className="navbar">
      <div className="navbar-container">
        <div className="navbar-brand">
          <Link to="/dashboard">HRM Payroll System</Link>
        </div>
        <div className="navbar-menu">
          <Link to="/dashboard" className="navbar-link">Dashboard</Link>
          <Link to="/employees" className="navbar-link">Employees</Link>
          <Link to="/salary-structures" className="navbar-link">Salary Structures</Link>
          <Link to="/leave-management" className="navbar-link">Leave Management</Link>
          <Link to="/payslips" className="navbar-link">Payslips</Link>
        </div>
        <div className="navbar-user">
          <span className="navbar-username">{user?.username}</span>
          <span className="navbar-role">{user?.role}</span>
          <button onClick={handleLogout} className="navbar-logout">
            Logout
          </button>
        </div>
      </div>
    </nav>
  )
}

export default Navbar