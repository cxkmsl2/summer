import request from '../utils/request'

export function startWork(data) {
  return request.post('/operator/start', data)
}
export function reportWork(data) {
  return request.post('/operator/report', data)
}
export function getOperatorTasks() {
  return request.get('/operator/tasks')
}
