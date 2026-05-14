import request from '@/utils/request'

export function listAssignments(params) {
  return request({
    url: '/assignments',
    method: 'get',
    params
  })
}

export function getAssignment(id) {
  return request({
    url: `/assignments/${id}`,
    method: 'get'
  })
}

export function createAssignment(data, fileNames) {
  // Use URL query parameters for files instead of params object to ensure correct format
  // Spring Boot might expect repeated params: ?files=a&files=b
  // But Axios params serialization usually handles this.
  // The issue might be mixing @RequestBody (JSON) and @RequestParam (Query) in POST.
  // Axios puts 'params' in query string, 'data' in body. This should be correct.
  
  // Let's try to be explicit about the query string if axios serialization is the issue.
  // Or check if 'files' param needs to be array or comma string.
  // Spring Default: comma separated string works for List<String>.
  
  let url = '/assignments'
  if (fileNames && fileNames.length > 0) {
      const params = new URLSearchParams()
      params.append('files', fileNames.join(','))
      url += `?${params.toString()}`
  }

  return request({
    url: url,
    method: 'post',
    data
  })
}

export function updateAssignment(data, fileNames) {
  return request({
    url: '/assignments',
    method: 'put',
    data,
    params: {
      files: fileNames ? fileNames.join(',') : undefined
    }
  })
}

export function deleteAssignment(id) {
  return request({
    url: `/assignments/${id}`,
    method: 'delete'
  })
}

export function publishAssignment(id) {
  return request({
    url: `/assignments/${id}/publish`,
    method: 'post'
  })
}
