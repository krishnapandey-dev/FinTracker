import api from './api'

export const categoryService = {
  getAll:      (type)     => api.get('/categories', { params: type ? { type } : {} }),
  getDefaults: ()         => api.get('/categories/defaults'),
  create:      (data)     => api.post('/categories', data),
  update:      (id, data) => api.put(`/categories/${id}`, data),
  delete:      (id)       => api.delete(`/categories/${id}`),
}

export const budgetService = {
  getCurrent:   ()              => api.get('/budgets'),
  getForMonth:  (year, month)   => api.get(`/budgets/${year}/${month}`),
  create:       (data)          => api.post('/budgets', data),
  update:       (id, data)      => api.put(`/budgets/${id}`, data),
  delete:       (id)            => api.delete(`/budgets/${id}`),
}

export const dashboardService = {
  getSummary: () => api.get('/dashboard/summary'),
}

export const reportService = {
  exportCsv: (startDate, endDate) =>
    api.get('/reports/export/csv', {
      params: { startDate, endDate },
      responseType: 'blob',
    }),
}
