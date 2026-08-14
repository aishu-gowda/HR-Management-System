import React, { useEffect, useState } from 'react'
import { dashboardAPI } from '../services/api'
import './Dashboard.css'

interface DashboardStats {
  totalEmployees: number
  pendingLeaveApplications: number
  totalEmployeesProcessed: number
  pendingPayroll: number
  payslipsSentSuccessfully: number
  failedEmailDeliveries: number
  leaveBalanceSummary: {
    totalCasualLeaveBalance: number
    totalSickLeaveBalance: number
    totalEarnedLeaveBalance: number
  }
}

const Dashboard: React.FC = () => {
  const [stats, setStats] = useState<DashboardStats | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    fetchDashboardStats()
  }, [])

  const fetchDashboardStats = async () => {
    try {
      const response = await dashboardAPI.getStats()
      setStats(response.data)
    } catch (err: any) {
      setError('Failed to load dashboard statistics')
    } finally {
      setLoading(false)
    }
  }

  if (loading) return <div className="loading">Loading dashboard...</div>
  if (error) return <div className="error">{error}</div>
  if (!stats) return <div className="error">No data available</div>

  return (
    <div className="dashboard">
      <h1 className="dashboard-title">HR Dashboard</h1>
      
      <div className="stats-grid">
        <div className="stat-card">
          <h3>Total Employees</h3>
          <p className="stat-value">{stats.totalEmployees}</p>
        </div>
        
        <div className="stat-card">
          <h3>Pending Leave Applications</h3>
          <p className="stat-value">{stats.pendingLeaveApplications}</p>
        </div>
        
        <div className="stat-card">
          <h3>Employees Processed</h3>
          <p className="stat-value">{stats.totalEmployeesProcessed}</p>
        </div>
        
        <div className="stat-card">
          <h3>Pending Payroll</h3>
          <p className="stat-value">{stats.pendingPayroll}</p>
        </div>
        
        <div className="stat-card success">
          <h3>Payslips Sent Successfully</h3>
          <p className="stat-value">{stats.payslipsSentSuccessfully}</p>
        </div>
        
        <div className="stat-card danger">
          <h3>Failed Email Deliveries</h3>
          <p className="stat-value">{stats.failedEmailDeliveries}</p>
        </div>
      </div>
      
      <div className="leave-summary-section">
        <h2>Leave Balance Summary</h2>
        <div className="leave-summary-grid">
          <div className="leave-summary-card">
            <h4>Casual Leave Balance</h4>
            <p className="leave-value">{stats.leaveBalanceSummary.totalCasualLeaveBalance}</p>
          </div>
          
          <div className="leave-summary-card">
            <h4>Sick Leave Balance</h4>
            <p className="leave-value">{stats.leaveBalanceSummary.totalSickLeaveBalance}</p>
          </div>
          
          <div className="leave-summary-card">
            <h4>Earned Leave Balance</h4>
            <p className="leave-value">{stats.leaveBalanceSummary.totalEarnedLeaveBalance}</p>
          </div>
        </div>
      </div>
    </div>
  )
}

export default Dashboard