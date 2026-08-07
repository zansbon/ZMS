import axios from 'axios'

const request = axios.create({
  baseURL: '/api',
  timeout: 60000
})

request.interceptors.request.use(
  config => {
    if (config.data instanceof FormData) {
      // 文件上传：删除所有层级的 Content-Type，让浏览器自动设置 multipart boundary
      delete config.headers['Content-Type']
      delete config.headers.common?.['Content-Type']
      delete config.headers.post?.['Content-Type']
      config.headers['Content-Type'] = undefined
    } else {
      config.headers['Content-Type'] = 'application/json;charset=UTF-8'
    }
    return config
  },
  error => Promise.reject(error)
)

request.interceptors.response.use(
  response => response.data,
  error => {
    console.error('Request error:', error)
    return Promise.reject(error)
  }
)

export default request
