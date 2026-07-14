import request from '../utils/request'

export function getBoms(materialId) {
  return request.get('/boms', { params: { materialId } })
}
export function getBomDetail(id) {
  return request.get(`/boms/${id}`)
}
export function createBom(data) {
  return request.post('/boms', data)
}
export function deleteBom(id) {
  return request.delete(`/boms/${id}`)
}
