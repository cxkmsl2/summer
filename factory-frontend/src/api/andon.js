import request from '../utils/request'

export function getActiveAndon() {
  return request.get('/andon/active')
}
export function triggerAndon(data) {
  return request.post('/andon', data)
}
export function handleAndon(id) {
  return request.put(`/andon/${id}/handle`)
}
export function resolveAndon(id, data) {
  return request.put(`/andon/${id}/resolve`, data)
}
