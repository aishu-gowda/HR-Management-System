import React, { useEffect, useState } from 'react'
import { payslipAPI, employeeAPI } from '../services/api'
import './Payslips.css'

interface Payslip {
  id: number
  employee: any
  payPeriod: string
  basicSalary: number
  hra: number
  specialAllowance: number
  grossSalary: number
  pfDeduction: number
  esiDeduction: number
  professionalTax: number
  totalDeductions: number
  netSalary: number
  casualLeaveBalance: number
  sickLeaveBalance: number
  earnedLeaveBalance: number
  emailSent: boolean
  emailStatus: string
  generatedAt: string
}

interface Employee {
  id: number
  employeeId: string
  firstName: string
  lastName: string
}

const Payslips: React.FC = () => {
  const [payslips, setPayslips] = useState<Payslip[]>([])
  const [employees, setEmployees] = useState<Employee[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [showGenerateModal, setShowGenerateModal] = useState(false)
  const [selectedYear, setSelectedYear] = useState(new Date().getFullYear())
  const [selectedMonth, setSelectedMonth] = useState(new Date().getMonth() + 1)
  const [selectedEmployee, setSelectedEmployee] = useState('')

  useEffect(() => {
    fetchPayslips()
    fetchEmployees()
  }, [])

  const fetchPayslips = async () => {
    try {
      const response = await payslipAPI.getAll()
      setPayslips(response.data)
    } catch (err: any) {
      setError('Failed to load payslips')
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

  const handleGenerateForEmployee = async () => {
    if (!selectedEmployee) {
      setError('Please select an employee')
      return
    }
    try {
      await payslipAPI.generate(parseInt(selectedEmployee), selectedYear, selectedMonth)
      setShowGenerateModal(false)
      fetchPayslips()
    } catch (err: any) {
      setError('Failed to generate payslip')
    }
  }

  const handleGenerateForAll = async () => {
    if (window.confirm('Generate payslips for all employees?')) {
      try {
        await payslipAPI.generateAll(selectedYear, selectedMonth)
        fetchPayslips()
      } catch (err: any) {
        setError('Failed to generate payslips')
      }
    }
  }

  const handleDownload = async (payslipId: number) => {
    try {
      const response = await payslipAPI.download(payslipId)
      const url = window.URL.createObjectURL(new Blob([response.data]))
      const link = document.createElement('a')
      link.href = url
      link.setAttribute('download', `payslip_${payslipId}.pdf`)
      document.body.appendChild(link)
      link.click()
      link.remove()
    } catch (err: any) {
      setError('Failed to download payslip')
    }
  }

  const handleSendEmail = async (payslipId: number) => {
    try {
      await payslipAPI.sendEmail(payslipId)
      fetchPayslips()
      alert('Payslip sent successfully!')
    } catch (err: any) {
      setError('Failed to send payslip email')
    }
  }

  const getPayPeriodDisplay = (payPeriod: string) => {
    const [year, month] = payPeriod.split('-')
    const monthNames = ['January', 'February', 'March', 'April', 'May', 'June',
                       'July', 'August', 'September', 'October', 'November', 'December']
    return `${monthNames[parseInt(month) - 1]} ${year}`
  }

  if (loading) return <div className="loading">Loading payslips...</div>
  if (error) return <div className="error">{error}</div>

  return (
    <div className="payslips-page">
      <div className="page-header">
        <h1>Payslips</h1>
        <div className="header-actions">
          <button className="btn btn-success" onClick={() => setShowGenerateModal(true)}>
            Generate Payslip
          </button>
          <button className="btn btn-primary" onClick={handleGenerateForAll}>
            Generate All
          </button>
        </div>
      </div>

      <div className="filter-section">
        <label>
          Year:
          <select
            value={selectedYear}
            onChange={(e) => setSelectedYear(parseInt(e.target.value))}
          >
            {Array.from({ length: 5 }, (_, i) => new Date().getFullYear() - i).map(year => (
              <option key={year} value={year}>{year}</option>
            ))}
          </select>
        </label>
        <label>
          Month:
          <select
            value={selectedMonth}
            onChange={(e) => setSelectedMonth(parseInt(e.target.value))}
          >
            {Array.from({ length: 12 }, (_, i) => i + 1).map(month => (
              <option key={month} value={month}>
                {new Date(0, month - 1).toLocaleString('default', { month: 'long' })}
              </option>
            ))}
          </select>
        </label>
      </div>

      <div className="table-container">
        <table className="table">
          <thead>
            <tr>
              <th>Employee</th>
              <th>Pay Period</th>
              <th>Basic Salary</th>
              <th>Gross Salary</th>
              <th>Net Salary</th>
              <th>Email Status</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {payslips.map((payslip) => (
              <tr key={payslip.id}>
                <td>
                  {payslip.employee?.firstName} {payslip.employee?.lastName}
                </td>
                <td>{getPayPeriodDisplay(payslip.payPeriod)}</td>
                <td>₹{payslip.basicSalary.toLocaleString()}</td>
                <td>₹{payslip.grossSalary.toLocaleString()}</td>
                <td>₹{payslip.netSalary.toLocaleString()}</td>
                <td>
                  {payslip.emailSent ? (
                    <span className="badge badge-success">Sent</span>
                  ) : (
                    <span className="badge badge-warning">Pending</span>
                  )}
                </td>
                <td>
                  <button
                    className="btn btn-primary"
                    onClick={() => handleDownload(payslip.id)}
                  >
                    Download
                  </button>
                  {!payslip.emailSent && (
                    <button
                      className="btn btn-success"
                      onClick={() => handleSendEmail(payslip.id)}
                    >
                      Send Email
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {showGenerateModal && (
        <div className="modal">
          <div className="modal-content">
            <h2>Generate Payslip</h2>
            <div className="form-group">
              <label>Employee</label>
              <select
                value={selectedEmployee}
                onChange={(e) => setSelectedEmployee(e.target.value)}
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
              <label>Year</label>
              <select
                value={selectedYear}
                onChange={(e) => setSelectedYear(parseInt(e.target.value))}
              >
                {Array.from({ length: 5 }, (_, i) => new Date().getFullYear() - i).map(year => (
                  <option key={year} value={year}>{year}</option>
                ))}
              </select>
            </div>
            <div className="form-group">
              <label>Month</label>
              <select
                value={selectedMonth}
                onChange={(e) => setSelectedMonth(parseInt(e.target.value))}
              >
                {Array.from({ length: 12 }, (_, i) => i + 1).map(month => (
                  <option key={month} value={month}>
                    {new Date(0, month - 1).toLocaleString('default', { month: 'long' })}
                  </option>
                ))}
              </select>
            </div>
            <div className="modal-actions">
              <button
                className="btn btn-primary"
                onClick={handleGenerateForEmployee}
              >
                Generate
              </button>
              <button
                className="btn btn-danger"
                onClick={() => setShowGenerateModal(false)}
              >
                Cancel
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}

export default Payslips