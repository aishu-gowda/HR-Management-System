import React, { useEffect, useState } from 'react'
import { leaveAPI, employeeAPI } from '../services/api'
import './LeaveManagement.css'

interface LeaveApplication {
  id: number
  employee: any
  leaveType: string
  startDate: string
  endDate: string
  days: number
  reason: string
  status: string
  rejectionReason?: string
  createdAt: string
}

interface Employee {
  id: number
  employeeId: string
  firstName: string
  lastName: string
}

const LeaveManagement: React.FC = () => {
  const [applications, setApplications] = useState<LeaveApplication[]>([])
  const [employees, setEmployees] = useState<Employee[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [showModal, setShowModal] = useState(false)
  const [formData, setFormData] = useState({
    employeeId: '',
    leaveType: 'CASUAL_LEAVE',
    startDate: '',
    endDate: '',
    reason: ''
  })

  useEffect(() => {
    fetchApplications()
    fetchEmployees()
  }, [])

  const fetchApplications = async () => {
    try {
      const response = await leaveAPI.getAll()
      setApplications(response.data)
    } catch (err: any) {
      setError('Failed to load leave applications')
    } finally {
      setLoading(false)
    }
  }

  const fetchEmployees = async () => {
    try {
      const response = await employeeAPI.getAll()
      setEmployees(response.data)
    } catch (err: any) {
      console.error('Failed to load employees')
    }
  }

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    try {
      const employee = employees.find(emp => emp.id === parseInt(formData.employeeId))
      if (!employee) {
        setError('Please select an employee')
        return
      }

      await leaveAPI.apply({
        employee: { id: parseInt(formData.employeeId) },
        leaveType: formData.leaveType,
        startDate: formData.startDate,
        endDate: formData.endDate,
        reason: formData.reason
      })
      setShowModal(false)
      resetForm()
      fetchApplications()
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to submit leave application')
    }
  }

  const handleApprove = async (applicationId: number) => {
    try {
      await leaveAPI.approve(applicationId)
      fetchApplications()
    } catch (err: any) {
      setError('Failed to approve leave application')
    }
  }

  const handleReject = async (applicationId: number) => {
    const rejectionReason = prompt('Please enter rejection reason:')
    if (rejectionReason) {
      try {
        await leaveAPI.reject(applicationId, rejectionReason)
        fetchApplications()
      } catch (err: any) {
        setError('Failed to reject leave application')
      }
    }
  }

  const resetForm = () => {
    setFormData({
      employeeId: '',
      leaveType: 'CASUAL_LEAVE',
      startDate: '',
      endDate: '',
      reason: ''
    })
  }

  const getStatusBadge = (status: string) => {
    switch (status) {
      case 'PENDING':
        return <span className="badge badge-warning">Pending</span>
      case 'APPROVED':
        return <span className="badge badge-success">Approved</span>
      case 'REJECTED':
        return <span className="badge badge-danger">Rejected</span>
      default:
        return <span className="badge badge-info">{status}</span>
    }
  }

  const getLeaveTypeLabel = (type: string) => {
    switch (type) {
      case 'CASUAL_LEAVE':
        return 'Casual Leave'
      case 'SICK_LEAVE':
        return 'Sick Leave'
      case 'EARNED_LEAVE':
        return 'Earned Leave'
      default:
        return type
    }
  }

  if (loading) return <div className="loading">Loading leave applications...</div>
  if (error) return <div className="error">{error}</div>

  return (
    <div className="leave-management-page">
      <div className="page-header">
        <h1>Leave Management</h1>
        <button className="btn btn-primary" onClick={() => setShowModal(true)}>
          Apply for Leave
        </button>
      </div>

      <div className="table-container">
        <table className="table">
          <thead>
            <tr>
              <th>Employee</th>
              <th>Leave Type</th>
              <th>Start Date</th>
              <th>End Date</th>
              <th>Days</th>
              <th>Reason</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {applications.map((application) => (
              <tr key={application.id}>
                <td>
                  {application.employee?.firstName} {application.employee?.lastName}
                </td>
                <td>{getLeaveTypeLabel(application.leaveType)}</td>
                <td>{new Date(application.startDate).toLocaleDateString()}</td>
                <td>{new Date(application.endDate).toLocaleDateString()}</td>
                <td>{application.days}</td>
                <td>{application.reason}</td>
                <td>{getStatusBadge(application.status)}</td>
                <td>
                  {application.status === 'PENDING' && (
                    <>
                      <button
                        className="btn btn-success"
                        onClick={() => handleApprove(application.id)}
                      >
                        Approve
                      </button>
                      <button
                        className="btn btn-danger"
                        onClick={() => handleReject(application.id)}
                      >
                        Reject
                      </button>
                    </>
                  )}
                  {application.status === 'REJECTED' && application.rejectionReason && (
                    <span className="rejection-reason">Reason: {application.rejectionReason}</span>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {showModal && (
        <div className="modal">
          <div className="modal-content">
            <h2>Apply for Leave</h2>
            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <label>Employee</label>
                <select
                  value={formData.employeeId}
                  onChange={(e) => setFormData({ ...formData, employeeId: e.target.value })}
                  required
                >
                  <option value="">Select Employee</option>
                  {employees.map((employee) => (
                    <option key={employee.id} value={employee.id}>
                      {employee.firstName} {employee.lastName} ({employee.employeeId})
                    </option>
                  ))}
                </select>
              </div>
              <div className="form-group">
                <label>Leave Type</label>
                <select
                  value={formData.leaveType}
                  onChange={(e) => setFormData({ ...formData, leaveType: e.target.value })}
                  required
                >
                  <option value="CASUAL_LEAVE">Casual Leave</option>
                  <option value="SICK_LEAVE">Sick Leave</option>
                  <option value="EARNED_LEAVE">Earned Leave</option>
                </select>
              </div>
              <div className="form-group">
                <label>Start Date</label>
                <input
                  type="date"
                  value={formData.startDate}
                  onChange={(e) => setFormData({ ...formData, startDate: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label>End Date</label>
                <input
                  type="date"
                  value={formData.endDate}
                  onChange={(e) => setFormData({ ...formData, endDate: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label>Reason</label>
                <textarea
                  value={formData.reason}
                  onChange={(e) => setFormData({ ...formData, reason: e.target.value })}
                  required
                  rows={3}
                />
              </div>
              <div className="modal-actions">
                <button type="submit" className="btn btn-primary">
                  Submit Application
                </button>
                <button
                  type="button"
                  className="btn btn-danger"
                  onClick={() => setShowModal(false)}
                >
                  Cancel
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  )
}

export default LeaveManagement