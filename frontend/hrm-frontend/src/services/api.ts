import axios from 'axios'

const API_BASE_URL = 'http://localhost:8080/api'

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
})

// Add token to requests
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// Handle response errors
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export const authAPI = {
  login: (username: string, password: string) =>
    api.post('/auth/login', { username, password }),
  register: (userData: any) =>
    api.post('/auth/register', userData),
}

export const employeeAPI = {
  getAll: () => api.get('/employees'),
  getById: (id: number) => api.get(`/employees/${id}`),
  getByEmployeeId: (employeeId: string) => api.get(`/employees/employee-id/${employeeId}`),
  create: (employeeData: any) => api.post('/employees', employeeData),
  update: (id: number, employeeData: any) => api.put(`/employees/${id}`, employeeData),
  delete: (id: number) => api.delete(`/employees/${id}`),
  assignSalaryStructure: (employeeId: number, salaryStructureId: number, changeReason?: string, changedBy?: string) =>
    api.post(`/employees/${employeeId}/assign-salary-structure/${salaryStructureId}`, null, {
      params: { changeReason, changedBy }
    }),
  assignUser: (employeeId: number, userId: number) =>
    api.post(`/employees/${employeeId}/assign-user/${userId}`),
}

export const salaryStructureAPI = {
  getAll: () => api.get('/salary-structures'),
  getById: (id: number) => api.get(`/salary-structures/${id}`),
  create: (structureData: any) => api.post('/salary-structures', structureData),
  update: (id: number, structureData: any) => api.put(`/salary-structures/${id}`, structureData),
  delete: (id: number) => api.delete(`/salary-structures/${id}`),
}

export const leaveAPI = {
  getAll: () => api.get('/leaves'),
  getByEmployee: (employeeId: number) => api.get(`/leaves/employee/${employeeId}`),
  getPending: () => api.get('/leaves/pending'),
  apply: (leaveData: any) => api.post('/leaves', leaveData),
  approve: (applicationId: number) => api.post(`/leaves/${applicationId}/approve`),
  reject: (applicationId: number, rejectionReason: string) =>
    api.post(`/leaves/${applicationId}/reject`, null, { params: { rejectionReason } }),
  getBalance: (employeeId: number) => api.get(`/leaves/balance/${employeeId}`),
  updateBalance: (employeeId: number, balanceData: any) =>
    api.put(`/leaves/balance/${employeeId}`, balanceData),
}

export const payslipAPI = {
  getAll: () => api.get('/payslips'),
  getByEmployee: (employeeId: number) => api.get(`/payslips/employee/${employeeId}`),
  getByPeriod: (year: number, month: number) => api.get(`/payslips/period/${year}/${month}`),
  get: (employeeId: number, year: number, month: number) =>
    api.get(`/payslips/employee/${employeeId}/period/${year}/${month}`),
  generate: (employeeId: number, year: number, month: number) =>
    api.post(`/payslips/generate/${employeeId}/${year}/${month}`),
  generateAll: (year: number, month: number) =>
    api.post(`/payslips/generate-all/${year}/${month}`),
  download: (payslipId: number) =>
    api.get(`/payslips/download/${payslipId}`, { responseType: 'blob' }),
  sendEmail: (payslipId: number) => api.post(`/payslips/send-email/${payslipId}`),
  getFailedEmails: () => api.get('/payslips/failed-emails'),
  retryEmail: (payslipId: number) => api.post(`/payslips/retry-email/${payslipId}`),
}

export const dashboardAPI = {
  getStats: () => api.get('/dashboard'),
  getPendingLeaves: () => api.get('/dashboard/pending-leaves'),
  getPayrollStatus: (year: number, month: number) =>
    api.get(`/dashboard/payroll-status/${year}/${month}`),
}

export default api