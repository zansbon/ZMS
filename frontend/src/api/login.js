import request from '@/utils/request'

export function login(username, password, captchaKey, captchaCode) {
  return request({
    url: '/login',
    method: 'post',
    data: { username, password, captchaKey, captchaCode }
  })
}

export function getCaptcha() {
  return request({
    url: '/captcha',
    method: 'get'
  })
}

export function getUserInfo(id) {
  return request({
    url: `/user/${id}`,
    method: 'get'
  })
}
