import request from '@/utils/request'

export function listWorks(params) {
  return request({
    url: '/excellent-works',
    method: 'get',
    params
  })
}

export function listMyWorks() {
  return request({
    url: '/excellent-works/my',
    method: 'get'
  })
}

export function getWorkDetail(id) {
  return request({
    url: `/excellent-works/${id}`,
    method: 'get'
  })
}

export function submitWork(data) {
  return request({
    url: '/excellent-works/submit',
    method: 'post',
    data
  })
}

export function uploadWorkImage(data) {
  return request({
    url: '/excellent-works/upload-image',
    method: 'post',
    data,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function likeWork(id) {
  return request({
    url: `/excellent-works/like/${id}`,
    method: 'post'
  })
}

export function deleteWork(id) {
  return request({
    url: `/excellent-works/${id}`,
    method: 'delete'
  })
}

export function auditWork(id, status) {
  return request({
    url: `/excellent-works/audit/${id}`,
    method: 'put',
    params: { status }
  })
}

export function updateWork(data) {
  return request({
    url: '/excellent-works/update',
    method: 'put',
    data
  })
}
