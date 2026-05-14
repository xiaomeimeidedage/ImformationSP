import request from '@/utils/request'

export function submitAssignment(assignmentId, data) {
  return request({
    url: `/submissions/${assignmentId}`,
    method: 'post',
    data
  })
}

export function getMySubmission(assignmentId) {
  return request({
    url: `/submissions/${assignmentId}/my`,
    method: 'get'
  })
}

export function listSubmissions(assignmentId) {
  return request({
    url: `/submissions/${assignmentId}/all`,
    method: 'get'
  })
}

export function gradeSubmission(submissionId, status) {
  return request({
    url: `/submissions/${submissionId}/grade`,
    method: 'post',
    params: { status }
  })
}
