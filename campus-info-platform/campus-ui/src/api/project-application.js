import request from '@/utils/request'

export function applyProject(data) {
  return request({
    url: '/project-applications/apply',
    method: 'post',
    data
  })
}

export function approveApplication(data) {
  return request({
    url: '/project-applications/approve',
    method: 'post',
    data
  })
}

export function getReceivedApplications() {
  return request({
    url: '/project-applications/received',
    method: 'get'
  })
}

export function getMyApplications() {
  return request({
    url: '/project-applications/my',
    method: 'get'
  })
}
