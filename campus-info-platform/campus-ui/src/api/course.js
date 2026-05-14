import request from '@/utils/request'

export function listCourses(params) {
  return request({
    url: '/courses',
    method: 'get',
    params
  })
}

export function getMyCourses() {
  return request({
    url: '/courses/my',
    method: 'get'
  })
}

export function createCourse(data) {
  return request({
    url: '/courses',
    method: 'post',
    data
  })
}

export function updateCourse(data) {
  return request({
    url: '/courses',
    method: 'put',
    data
  })
}

export function enrollStudent(courseId) {
  return request({
    url: `/courses/${courseId}/enroll`,
    method: 'post'
  })
}

export function unenrollStudent(courseId) {
  return request({
    url: `/courses/${courseId}/unenroll`,
    method: 'delete'
  })
}

export function getCourseStudents(courseId) {
  return request({
    url: `/courses/${courseId}/students`,
    method: 'get'
  })
}
