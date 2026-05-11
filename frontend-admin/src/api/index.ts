import request from './request'

/* ─── Auth ─── */
export function login(data: { username: string; password: string }) {
  return request.post('/api/auth/login', data)
}

export function getAuthInfo() {
  return request.get('/api/auth/info')
}

/* ─── Dashboard ─── */
export function getDashboardStats() {
  return request.get('/api/admin/dashboard/stats')
}

export function getDashboardTrends() {
  return request.get('/api/admin/dashboard/trends')
}

/* ─── Resources ─── */
export function getResources(params: {
  page: number
  size: number
  keyword?: string
  status?: number | string
}) {
  return request.get('/api/admin/resources', { params })
}

export function updateResourceStatus(id: number, status: number) {
  return request.put(`/api/admin/resources/${id}/status`, { status })
}

export function approveResource(id: number) {
  return request.put(`/api/admin/resources/${id}/approve`)
}

export function rejectResource(id: number) {
  return request.put(`/api/admin/resources/${id}/reject`)
}

/** 资源详情（与用户端共用 /api/resources） */
export function getResourceDetail(id: number | string) {
  return request.get(`/api/resources/${id}`)
}

/** 新建资源 */
export function createResource(data: {
  title: string
  description?: string
  url?: string
  coverImage?: string
  fileType?: string
  fileSize?: number
  categoryId?: number
  tagIds?: number[]
}) {
  return request.post('/api/resources', data)
}

/** 更新资源 */
export function updateResource(
  id: number | string,
  data: {
    title: string
    description?: string
    url?: string
    coverImage?: string
    fileType?: string
    fileSize?: number
    categoryId?: number
    tagIds?: number[]
  }
) {
  return request.put(`/api/resources/${id}`, data)
}

/** 删除资源 */
export function deleteResource(id: number | string) {
  return request.delete(`/api/resources/${id}`)
}

/** 标签列表（用于新建/编辑资源） */
export function getTags(params?: { keyword?: string }) {
  return request.get('/api/tags', { params })
}

export function createTag(data: { name: string }) {
  return request.post('/api/tags', data)
}

export function updateTag(id: number | string, data: { name: string }) {
  return request.put(`/api/tags/${id}`, data)
}

export function deleteTag(id: number | string) {
  return request.delete(`/api/tags/${id}`)
}

/* ─── Users ─── */
export function getUsers(params: {
  page: number
  size: number
  keyword?: string
}) {
  return request.get('/api/admin/users', { params })
}

export function updateUserStatus(id: number, status: number) {
  return request.put(`/api/admin/users/${id}/status`, { status })
}

/* ─── Categories ─── */
export function getCategoryTree() {
  return request.get('/api/categories')
}

export function getCategoryList() {
  return request.get('/api/admin/categories')
}

export function createCategory(data: {
  name: string
  parentId?: number
  icon?: string
  sortOrder?: number
  status?: number
}) {
  return request.post('/api/admin/categories', data)
}

export function updateCategory(
  id: number,
  data: {
    name: string
    parentId?: number
    icon?: string
    sortOrder?: number
    status?: number
  },
) {
  return request.put(`/api/admin/categories/${id}`, data)
}

export function deleteCategory(id: number) {
  return request.delete(`/api/admin/categories/${id}`)
}

/* ─── Logs ─── */
export function getLogs(params: {
  page: number
  size: number
  keyword?: string
}) {
  return request.get('/api/admin/logs', { params })
}
