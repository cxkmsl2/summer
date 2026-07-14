import request from '../utils/request'

export function getRoles() {
  return request.get('/roles')
}
