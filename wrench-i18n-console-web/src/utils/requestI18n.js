import axios from 'axios'
import { ElMessage } from 'element-plus'
import { getToken, removeToken } from '@/utils/auth'

// 国际化控制面接口使用 {success, code:'0000', info, data} 信封，与Wrench i18n的 AjaxResult 分开处理
const service = axios.create({
  baseURL: import.meta.env.VITE_APP_BASE_API,
  timeout: 30000,
  headers: { 'Content-Type': 'application/json;charset=utf-8' }
})

service.interceptors.request.use(config => {
  if (getToken()) {
    config.headers['Authorization'] = 'Bearer ' + getToken()
  }
  if (typeof FormData !== 'undefined' && config.data instanceof FormData) {
    delete config.headers['Content-Type']
  }
  return config
})

function redirectLogin() {
  removeToken()
  ElMessage.error('登录状态已过期，请重新登录')
  window.location.href = '/login'
  return Promise.reject(new Error('unauthorized'))
}

service.interceptors.response.use(res => {
  if (res.config && res.config.responseType === 'blob') {
    return res
  }
  const body = res.data
  if (body && body.success && body.code === '0000') {
    return body.data
  }
  const code = body ? body.code : undefined
  if (code === '4001' || code === 401) {
    return redirectLogin()
  }
  const msg = (body && (body.info || body.msg)) || '请求失败'
  ElMessage.error(msg)
  return Promise.reject(new Error(msg))
}, error => {
  const status = error.response ? error.response.status : 0
  if (status === 401) {
    return redirectLogin()
  }
  ElMessage.error(status ? `接口异常（${status}）` : '网络异常，请稍后重试')
  return Promise.reject(error)
})

export default service
