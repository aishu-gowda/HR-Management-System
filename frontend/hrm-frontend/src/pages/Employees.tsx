import React, { useEffect, useState } from 'react'
import { employeeAPI, salaryStructureAPI } from '../services/api'
import './Employees.css'

interface Employee {
  id: number
  employeeId: string
  firstName: string
  lastName: string
  email: string
  department: string
  designation: string
  dateOfJoining: string
  phoneNumber: string
  salaryStructure?: any
  leaveBalance?: any
}

interface SalaryStructure {
  id: number
  name: string
  basicSalary: number
  hra: number
  specialAllowance: number
  netSalary: number
}

const Employees: React.FC = () => {
  const [employees, setEmployees] = useState<Employee[]>([])
  const [salaryStructures, setSalaryStructures] = useState<SalaryStructure[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [showModal, setShowModal] = useState(false)
  const [editingEmployee, setEditingEmployee] = useState<Employee | null>(null)
  const [formData, setFormData] = useState({
    employeeId: '',
    firstName: '',
    lastName: '',
    email: '',
    department: '',
    designation: '',
    dateOfJoining: '',
    phoneNumber: '',
    salaryStructureId: ''
  })

  useEffect(() => {
    fetchEmployees()
    fetchSalaryStructures()
  }, [])

  const fetchEmployees = async () => {
    try {
      const response = await employeeAPI.getAll()
      setEmployees(response.data)
    } catch (err: any) {
      setError('Failed to load employees')
    } finally {
      setLoading(false)
    }
  }

  const fetchSalaryStructures = async () => {
    try {
      const response = await salaryStructureAPI.getAll()
      setSalaryStructures(response.data)
    } catch (err: any) {
      console.error('Failed to load salary structures')
    }
  }

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    try {
      if (editingEmployee) {
        await employeeAPI.update(editingEmployee.id, formData)
      } else {
        await employeeAPI.create(formData)
      }
      setShowModal(false)
      setEditingEmployee(null)
      resetForm()
      fetchEmployees()
    } catch (err: any) {
      setError('Failed to save employee')
    }
  }

  const handleEdit = (employee: Employee) => {
    setEditingEmployee(employee)
    setFormData({
      employeeId: employee.employeeId,
      firstName: employee.firstName,
      lastName: employee.lastName,
      email: employee.email,
      department: employee.department,
      designation: employee.designation,
      dateOfJoining: employee.dateOfJoining,
      phoneNumber: employee.phoneNumber,
      salaryStructureId: employee.salaryStructure?.id || ''
    })
    setShowModal(true)
  }

  const handleDelete = async (id: number) => {
    if (window.confirm('Are you sure you want to delete this employee?')) {
      try {
        await employeeAPI.delete(id)
        fetchEmployees()
      } catch (err: any) {
        setError('Failed to delete employee')
      }
    }
  }

  const handleAssignSalaryStructure = async (employeeId: number, salaryStructureId: string) => {
    try {
      await employeeAPI.assignSalaryStructure(employeeId, parseInt(salaryStructureId))
      fetchEmployees()
    } catch (err: any) {
      setError('Failed to assign salary structure')
    }
  }

  const resetForm = () => {
    setFormData({
      employeeId: '',
      firstName: '',
      lastName: '',
      email: '',
      department: '',
      designation: '',
      dateOfJoining: '',
      phoneNumber: '',
      salaryStructureId: ''
    })
  }

  const openModal = () => {
    resetForm()
    setEditingEmployee(null)
    setShowModal(true)
  }

  if (loading) return <div className="loading">Loading employees...</div>
  if (error) return <div className="error">{error}</div>

  return (
    <div className="employees-page">
      <div className="page-header">
        <h1>Employees</h1>
        <button className="btn btn-primary" onClick={openModal}>
          Add Employee
        </button>
      </div>

      <div className="table-container">
        <table className="table">
          <thead>
            <tr>
              <th>Employee ID</th>
              <th>Name</th>
              <th>Email</th>
              <th>Department</th>
              <th>Designation</th>
              <th>Salary Structure</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {employees.map((employee) => (
              <tr key={employee.id}>
                <td>{employee.employeeId}</td>
                <td>{employee.firstName} {employee.lastName}</td>
                <td>{employee.email}</td>
                <td>{employee.department}</td>
                <td>{employee.designation}</td>
                <td>
                  {employee.salaryStructure ? (
                    <span className="badge badge-success">
                      {employee.salaryStructure.name}
                    </span>
                  ) : (
                    <select
                      value=""
                      onChange={(e) => handleAssignSalaryStructure(employee.id, e.target.value)}
                      className="form-control"
                    >
                      <option value="">Assign Structure</option>
                      {salaryStructures.map((ss) => (
                        <option key={ss.id} value={ss.id}>
                          {ss.name}
                        </option>
                      ))}
                    </select>
                  )}
                </td>
                <td>
                  <button
                    className="btn btn-warning"
                    onClick={() => handleEdit(employee)}
                  >
                    Edit
                  </button>
                  <button
                    className="btn btn-danger"
                    onClick={() => handleDelete(employee.id)}
                  >
                    Delete
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {showModal && (
        <div className="modal">
          <div className="modal-content">
            <h2>{editingEmployee ? 'Edit Employee' : 'Add Employee'}</h2>
            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <label>Employee ID</label>
                <input
                  type="text"
                  value={formData.employeeId}
                  onChange={(e) => setFormData({ ...formData, employeeId: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label>First Name</label>
                <input
                  type="text"
                  value={formData.firstName}
                  onChange={(e) => setFormData({ ...formData, firstName: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label>Last Name</label>
                <input
                  type="text"
                  value={formData.lastName}
                  onChange={(e) => setFormData({ ...formData, lastName: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label>Email</label>
                <input
                  type="email"
                  value={formData.email}
                  onChange={(e) => setFormData({ ...formData, email: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label>Department</label>
                <input
                  type="text"
                  value={formData.department}
                  onChange={(e) => setFormData({ ...formData, department: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label>Designation</label>
                <input
                  type="text"
                  value={formData.designation}
                  onChange={(e) => setFormData({ ...formData, designation: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label>Date of Joining</label>
                <input
                  type="date"
                  value={formData.dateOfJoining}
                  onChange={(e) => setFormData({ ...formData, dateOfJoining: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label>Phone Number</label>
                <input
                  type="tel"
                  value={formData.phoneNumber}
                  onChange={(e) => setFormData({ ...formData, phoneNumber: e.target.value })}
                  required
                />
              </div>
              <div className="modal-actions">
                <button type="submit" className="btn btn-primary">
                  {editingEmployee ? 'Update' : 'Create'}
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

export default Employees