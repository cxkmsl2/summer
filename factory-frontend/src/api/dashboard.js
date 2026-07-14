import request from '../utils/request'

export function getMetrics() {
  return request.get('/dashboard/metrics')
}
export function getProductionTrend() {
  return request.get('/dashboard/production-trend')
}
export function getQualityDistribution() {
  return request.get('/dashboard/quality-distribution')
}
