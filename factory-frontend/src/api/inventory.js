import request from '../utils/request'

export function getInventory(params) {
  return request.get('/inventory', { params })
}
export function issueMaterial(data) {
  return request.post('/inventory/issue', data)
}
export function receiptGoods(data) {
  return request.post('/inventory/receipt', data)
}
export function shipOrder(orderId) {
  return request.post(`/inventory/ship/${orderId}`)
}
export function getTransactions(materialId) {
  return request.get('/inventory/transactions', { params: { materialId } })
}
