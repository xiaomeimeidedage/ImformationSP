import request from '@/utils/request'

export function listOpportunities(params) {
  return request({
    url: '/opportunities',
    method: 'get',
    params
  })
}

export function getOpportunityDetail(id) {
  return request({
    url: `/opportunities/${id}`,
    method: 'get'
  })
}

export function publishOpportunity(data) {
  return request({
    url: '/opportunities/publish',
    method: 'post',
    data
  })
}

export function deleteOpportunity(id) {
  return request({
    url: `/opportunities/${id}`,
    method: 'delete'
  })
}

export function updateOpportunity(data) {
  return request({
    url: '/opportunities/update',
    method: 'put',
    data
  })
}
