import request from '@/utils/request'

export function listMaterials(params) {
  return request({
    url: '/materials',
    method: 'get',
    params
  })
}

export function uploadMaterial(data) {
  return request({
    url: '/materials/upload',
    method: 'post',
    data
  })
}

export function deleteMaterial(id) {
  return request({
    url: `/materials/${id}`,
    method: 'delete'
  })
}

export function downloadMaterial(id) {
  return request({
    url: `/materials/download/${id}`,
    method: 'get'
  })
}

export function updateMaterial(data) {
  return request({
    url: '/materials/update',
    method: 'put',
    data
  })
}
