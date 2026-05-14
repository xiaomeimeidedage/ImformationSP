import request from '@/utils/request'

export function listMyProjects() {
  return request({
    url: '/projects/my',
    method: 'get'
  })
}

export function listAllProjects() {
  return request({
    url: '/projects/all',
    method: 'get'
  })
}

export function createProject(data) {
  return request({
    url: '/projects/create',
    method: 'post',
    data
  })
}

export function joinProject(inviteCode) {
  return request({
    url: '/projects/join',
    method: 'post',
    params: { inviteCode }
  })
}

export function getProjectDetail(id) {
  return request({
    url: `/projects/${id}`,
    method: 'get'
  })
}

export function createTask(data) {
  return request({
    url: '/projects/tasks',
    method: 'post',
    data
  })
}

export function updateTaskStatus(id, status) {
  return request({
    url: `/projects/tasks/${id}/status`,
    method: 'put',
    data: { status }
  })
}

export function deleteTask(id) {
  return request({
    url: `/projects/tasks/${id}`,
    method: 'delete'
  })
}

export function removeMember(projectId, userId) {
  return request({
    url: `/projects/${projectId}/members/${userId}`,
    method: 'delete'
  })
}

export function deleteProject(id) {
  return request({
    url: `/projects/${id}`,
    method: 'delete'
  })
}

export function listProjectsForAudit(params) {
  return request({
    url: '/projects/audit/list',
    method: 'get',
    params
  })
}

export function auditProject(id, status, comment) {
  return request({
    url: `/projects/${id}/audit`,
    method: 'post',
    data: { status, comment }
  })
}
