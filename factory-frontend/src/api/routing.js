import request from '../utils/request'

export function getRoutings(materialId) {
  return request.get('/routings', { params: { materialId } })
}
export function getRoutingDetail(id) {
  return request.get(`/routings/${id}`)
}
export function createRouting(data) {
  return request.post('/routings', data)
}
export function deleteRouting(id) {
  return request.delete(`/routings/${id}`)
}
