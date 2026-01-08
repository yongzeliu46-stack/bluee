import axios, { AxiosInstance } from 'axios'

const api: AxiosInstance = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
})

// 租户管理API
export const tenantApi = {
  list: (page: number, pageSize: number, search?: string, status?: string) =>
    api.get('/tenants/list', { params: { page, pageSize, search, status } }),
  get: (id: number) => api.get(`/tenants/${id}`),
  create: (data: any) => api.post('/tenants', data),
  update: (id: number, data: any) => api.put(`/tenants/${id}`, data),
  delete: (id: number) => api.delete(`/tenants/${id}`),
}

// 功能开关API
export const featureApi = {
  list: (tenantId: number) => api.get(`/features/${tenantId}`),
  upsert: (tenantId: number, featureName: string, featureKey: string, enabled: number) =>
    api.post('/features', null, { params: { tenantId, featureName, featureKey, enabled } }),
  toggle: (tenantId: number, featureKey: string, enabled: number) =>
    api.put('/features/toggle', null, { params: { tenantId, featureKey, enabled } }),
  delete: (tenantId: number, featureKey: string) =>
    api.delete('/features', { params: { tenantId, featureKey } }),
}

// 版本管理API
export const versionApi = {
  list: (tenantId: number) => api.get(`/versions/${tenantId}`),
  create: (tenantId: number, version: string, description?: string, activatedAt?: string) =>
    api.post('/versions', null, { params: { tenantId, version, description, activatedAt } }),
  activate: (versionId: number) => api.put(`/versions/${versionId}/activate`),
  getActive: (tenantId: number) => api.get(`/versions/${tenantId}/active`),
}

// 资源管理API
export const resourceApi = {
  getUsage: (tenantId: number, limit: number = 100) =>
    api.get(`/resources/usage/${tenantId}`, { params: { limit } }),
  record: (tenantId: number, resourceType: string, resourceName: string, quantity: string, unit: string, cost?: string) =>
    api.post('/resources/record', null, { params: { tenantId, resourceType, resourceName, quantity, unit, cost } }),
  getStats: (startDate: string, endDate: string) =>
    api.get('/resources/stats', { params: { startDate, endDate } }),
  getTenantStats: (tenantId: number, startDate: string, endDate: string) =>
    api.get(`/resources/stats/${tenantId}`, { params: { startDate, endDate } }),
}

// 导出API
export const exportApi = {
  exportTenantsCSV: (search?: string, status?: string) =>
    api.get('/export/tenants/csv', { params: { search, status }, responseType: 'blob' }),
  exportTenantsExcel: (search?: string, status?: string) =>
    api.get('/export/tenants/excel', { params: { search, status }, responseType: 'blob' }),
  exportResourcesCSV: (startDate: string, endDate: string) =>
    api.get('/export/resources/csv', { params: { startDate, endDate }, responseType: 'blob' }),
  exportResourcesExcel: (startDate: string, endDate: string) =>
    api.get('/export/resources/excel', { params: { startDate, endDate }, responseType: 'blob' }),
  exportTenantResourcesCSV: (tenantId: number, startDate: string, endDate: string) =>
    api.get(`/export/tenant-resources/csv/${tenantId}`, { params: { startDate, endDate }, responseType: 'blob' }),
  exportTenantResourcesExcel: (tenantId: number, startDate: string, endDate: string) =>
    api.get(`/export/tenant-resources/excel/${tenantId}`, { params: { startDate, endDate }, responseType: 'blob' }),
}

export default api
