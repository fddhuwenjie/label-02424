import request from './request'

/* ── Auth ── */
export function login(data: { username: string; password: string }) {
  return request.post('/api/auth/login', data)
}

export function register(data: { username: string; password: string; nickname: string; email: string }) {
  return request.post('/api/auth/register', data)
}

export function getUserInfo() {
  return request.get('/api/auth/info')
}

export function updateInterests(interests: string) {
  return request.put('/api/auth/interests', { interests })
}

/* ── Resources ── */
export function getResources(params: {
  page?: number
  size?: number
  keyword?: string
  categoryId?: number | string
  tagId?: number | string
}) {
  return request.get('/api/resources', { params })
}

export function getResourceById(id: number | string) {
  return request.get(`/api/resources/${id}`)
}

export function getRecommendResources() {
  return request.get('/api/resources/recommend')
}

export function createResource(data: {
  title: string
  description: string
  url: string
  coverImage?: string
  fileType?: string
  fileSize?: number
  categoryId: number
  tagIds: number[]
}) {
  return request.post('/api/resources', data)
}

/* ── Categories ── */
export function getCategories() {
  return request.get('/api/categories')
}

/* ── Tags ── */
export function getTags() {
  return request.get('/api/tags')
}

export function getHotTags() {
  return request.get('/api/tags/hot')
}

/* ── Favorites ── */
export function getFavorites(params: { page?: number; size?: number }) {
  return request.get('/api/favorites', { params })
}

export function addFavorite(resourceId: number | string) {
  return request.post(`/api/favorites/${resourceId}`)
}

export function removeFavorite(resourceId: number | string) {
  return request.delete(`/api/favorites/${resourceId}`)
}

export function checkFavorite(resourceId: number | string) {
  return request.get(`/api/favorites/check/${resourceId}`)
}

/* ── Ratings ── */
export function submitRating(data: { resourceId: number | string; score: number; comment: string }) {
  return request.post('/api/ratings', data)
}

export function getResourceRatings(resourceId: number | string) {
  return request.get(`/api/ratings/resource/${resourceId}`)
}

/* ── File Upload ── */
export function uploadFile(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/api/files/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
