import request from '../utils/request'

export function getInspections(params) {
  return request.get('/qc', { params })
}
export function getInspectionDetail(id) {
  return request.get(`/qc/${id}`)
}
export function createInspection(data) {
  return request.post('/qc', data)
}
