import request from '@/utils/request'

export function listResources(params) {
  return request({
    url: '/academic-resources',
    method: 'get',
    params
  })
}

export function listMyResources() {
  return request({
    url: '/academic-resources/my',
    method: 'get'
  })
}

export function submitResource(data) {
  return request({
    url: '/academic-resources/submit',
    method: 'post',
    data
  })
}

export function auditResource(id, status) {
  return request({
    url: `/academic-resources/audit/${id}`,
    method: 'put',
    params: { status }
  })
}

export function deleteResource(id) {
  return request({
    url: `/academic-resources/${id}`,
    method: 'delete'
  })
}
