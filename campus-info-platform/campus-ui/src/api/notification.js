import request from '@/utils/request'

export function listMyNotifications() {
  return request({
    url: '/notifications',
    method: 'get'
  })
}

export function readNotification(id) {
  return request({
    url: `/notifications/${id}/read`,
    method: 'put'
  })
}

export function readAllNotifications() {
  return request({
    url: '/notifications/read-all',
    method: 'put'
  })
}

export function getUnreadCount() {
  return request({
    url: '/notifications/unread-count',
    method: 'get'
  })
}
