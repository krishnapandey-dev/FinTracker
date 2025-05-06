import api from './api'

export const transactionService = {
  create:       (data)                          => api.post('/transactions', data),
  update:       (id, data)                      => api.put(`/transactions/${id}`, data),
  delete:       (id)                            => api.delete(`/transactions/${id}`),
  getAll:       (params)                        => api.get('/transactions', { params }),
  getById:      (id)                            => api.get(`/transactions/${id}`),
  getByType:    (type)                          => api.get(`/transactions/type/${type}`),
  getByRange:   (startDate, endDate)            => api.get('/transactions/range', { params: { startDate, endDate } }),
}
