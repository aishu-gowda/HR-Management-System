import React, { useEffect, useState } from 'react'
import { salaryStructureAPI } from '../services/api'
import './SalaryStructures.css'

interface SalaryStructure {
  id: number
  name: string
  basicSalary: number
  hra: number
  specialAllowance: number
  grossSalary: number
  pfDeduction: number
  esiDeduction: number
  professionalTax: number
  totalDeductions: number
  netSalary: number
}

const SalaryStructures: React.FC = () => {
  const [structures, setStructures] = useState<SalaryStructure[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [showModal, setShowModal] = useState(false)
  const [editingStructure, setEditingStructure] = useState<SalaryStructure | null>(null)
  const [formData, setFormData] = useState({
    name: '',
    basicSalary: '',
    hra: '',
    specialAllowance: '',
    pfDeduction: '',
    esiDeduction: '',
    professionalTax: ''
  })

  useEffect(() => {
    fetchStructures()
  }, [])

  const fetchStructures = async () => {
    try {
      const response = await salaryStructureAPI.getAll()
      setStructures(response.data)
    } catch (err: any) {
      setError('Failed to load salary structures')
    } finally {
      setLoading(false)
    }
  }

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    try {
      const data = {
        ...formData,
        basicSalary: parseFloat(formData.basicSalary),
        hra: parseFloat(formData.hra),
        specialAllowance: parseFloat(formData.specialAllowance),
        pfDeduction: parseFloat(formData.pfDeduction),
        esiDeduction: parseFloat(formData.esiDeduction),
        professionalTax: parseFloat(formData.professionalTax)
      }

      if (editingStructure) {
        await salaryStructureAPI.update(editingStructure.id, data)
      } else {
        await salaryStructureAPI.create(data)
      }
      setShowModal(false)
      setEditingStructure(null)
      resetForm()
      fetchStructures()
    } catch (err: any) {
      setError('Failed to save salary structure')
    }
  }

  const handleEdit = (structure: SalaryStructure) => {
    setEditingStructure(structure)
    setFormData({
      name: structure.name,
      basicSalary: structure.basicSalary.toString(),
      hra: structure.hra.toString(),
      specialAllowance: structure.specialAllowance.toString(),
      pfDeduction: structure.pfDeduction.toString(),
      esiDeduction: structure.esiDeduction.toString(),
      professionalTax: structure.professionalTax.toString()
    })
    setShowModal(true)
  }

  const handleDelete = async (id: number) => {
    if (window.confirm('Are you sure you want to delete this salary structure?')) {
      try {
        await salaryStructureAPI.delete(id)
        fetchStructures()
      } catch (err: any) {
        setError('Failed to delete salary structure')
      }
    }
  }

  const resetForm = () => {
    setFormData({
      name: '',
      basicSalary: '',
      hra: '',
      specialAllowance: '',
      pfDeduction: '',
      esiDeduction: '',
      professionalTax: ''
    })
  }

  const openModal = () => {
    resetForm()
    setEditingStructure(null)
    setShowModal(true)
  }

  const calculateTotals = () => {
    const basic = parseFloat(formData.basicSalary) || 0
    const hra = parseFloat(formData.hra) || 0
    const special = parseFloat(formData.specialAllowance) || 0
    const pf = parseFloat(formData.pfDeduction) || 0
    const esi = parseFloat(formData.esiDeduction) || 0
    const pt = parseFloat(formData.professionalTax) || 0

    return {
      grossSalary: basic + hra + special,
      totalDeductions: pf + esi + pt,
      netSalary: basic + hra + special - pf - esi - pt
    }
  }

  const totals = calculateTotals()

  if (loading) return <div className="loading">Loading salary structures...</div>
  if (error) return <div className="error">{error}</div>

  return (
    <div className="salary-structures-page">
      <div className="page-header">
        <h1>Salary Structures</h1>
        <button className="btn btn-primary" onClick={openModal}>
          Add Salary Structure
        </button>
      </div>

      <div className="table-container">
        <table className="table">
          <thead>
            <tr>
              <th>Name</th>
              <th>Basic Salary</th>
              <th>HRA</th>
              <th>Special Allowance</th>
              <th>Gross Salary</th>
              <th>Total Deductions</th>
              <th>Net Salary</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {structures.map((structure) => (
              <tr key={structure.id}>
                <td>{structure.name}</td>
                <td>₹{structure.basicSalary.toLocaleString()}</td>
                <td>₹{structure.hra.toLocaleString()}</td>
                <td>₹{structure.specialAllowance.toLocaleString()}</td>
                <td>₹{structure.grossSalary.toLocaleString()}</td>
                <td>₹{structure.totalDeductions.toLocaleString()}</td>
                <td>₹{structure.netSalary.toLocaleString()}</td>
                <td>
                  <button
                    className="btn btn-warning"
                    onClick={() => handleEdit(structure)}
                  >
                    Edit
                  </button>
                  <button
                    className="btn btn-danger"
                    onClick={() => handleDelete(structure.id)}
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
            <h2>{editingStructure ? 'Edit Salary Structure' : 'Add Salary Structure'}</h2>
            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <label>Name</label>
                <input
                  type="text"
                  value={formData.name}
                  onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label>Basic Salary (₹)</label>
                <input
                  type="number"
                  value={formData.basicSalary}
                  onChange={(e) => setFormData({ ...formData, basicSalary: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label>HRA (₹)</label>
                <input
                  type="number"
                  value={formData.hra}
                  onChange={(e) => setFormData({ ...formData, hra: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label>Special Allowance (₹)</label>
                <input
                  type="number"
                  value={formData.specialAllowance}
                  onChange={(e) => setFormData({ ...formData, specialAllowance: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label>PF Deduction (₹)</label>
                <input
                  type="number"
                  value={formData.pfDeduction}
                  onChange={(e) => setFormData({ ...formData, pfDeduction: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label>ESI Deduction (₹)</label>
                <input
                  type="number"
                  value={formData.esiDeduction}
                  onChange={(e) => setFormData({ ...formData, esiDeduction: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label>Professional Tax (₹)</label>
                <input
                  type="number"
                  value={formData.professionalTax}
                  onChange={(e) => setFormData({ ...formData, professionalTax: e.target.value })}
                  required
                />
              </div>

              <div className="totals-preview">
                <h3>Preview</h3>
                <p>Gross Salary: ₹{totals.grossSalary.toLocaleString()}</p>
                <p>Total Deductions: ₹{totals.totalDeductions.toLocaleString()}</p>
                <p>Net Salary: ₹{totals.netSalary.toLocaleString()}</p>
              </div>

              <div className="modal-actions">
                <button type="submit" className="btn btn-primary">
                  {editingStructure ? 'Update' : 'Create'}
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

export default SalaryStructures