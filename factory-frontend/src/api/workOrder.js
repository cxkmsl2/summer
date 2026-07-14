import request from '../utils/request'

export function getWorkOrders(params) {
  return request.get('/work-orders', { params })
}
export function getWorkOrderDetail(id) {
  return request.get(`/work-orders/${id}`)
}
export function createWorkOrder(data) {
  return request.post('/work-orders', data)
}
export function releaseWorkOrder(id, data) {
  return request.put(`/work-orders/${id}/release`, data)
}
export function closeWorkOrder(id) {
  return request.put(`/work-orders/${id}/close`)
}
