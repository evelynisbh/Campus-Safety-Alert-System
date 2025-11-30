// 日期格式化
export function formatDate(date, fmt = 'YYYY-MM-DD HH:mm:ss') {
  if (!date) return ''
  date = new Date(date)
  const o = {
    'M+': date.getMonth() + 1,
    'D+': date.getDate(),
    'H+': date.getHours(),
    'm+': date.getMinutes(),
    's+': date.getSeconds(),
    'q+': Math.floor((date.getMonth() + 3) / 3),
    'S': date.getMilliseconds()
  }
  
  if (/(Y+)/.test(fmt)) {
    fmt = fmt.replace(RegExp.$1, (date.getFullYear() + '').substr(4 - RegExp.$1.length))
  }
  
  for (let k in o) {
    if (new RegExp('(' + k + ')').test(fmt)) {
      fmt = fmt.replace(RegExp.$1, (RegExp.$1.length === 1) ? (o[k]) : (('00' + o[k]).substr(('' + o[k]).length)))
    }
  }
  return fmt
}

// 处理头像URL
export function getImageUrl(url) {
  const API_BASE_URL = 'http://localhost:8080'
  
  if (!url) return 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'
  
  // 如果是完整URL（包含http或https），直接返回
  if (url.startsWith('http://') || url.startsWith('https://')) {
    return url
  }
  
  // 处理不同格式的路径
  if (url.startsWith('/uploads/')) {
    return `${API_BASE_URL}/api/uploads${url.substring(8)}`
  }
  
  if (url.startsWith('uploads/')) {
    return `${API_BASE_URL}/api/uploads/${url.substring(8)}`
  }
  
  // 否则拼接API基础URL和路径
  return `${API_BASE_URL}${url}`
}

// 获取用户头像
export function getUserAvatar(user = null) {
  // 如果有用户信息并且有头像，返回处理后的头像URL
  if (user && user.avatar) {
    return getImageUrl(user.avatar)
  }
  
  // 从localStorage获取用户信息
  if (!user) {
    try {
      user = JSON.parse(localStorage.getItem('user'))
      if (user && user.avatar) {
        return getImageUrl(user.avatar)
      }
    } catch (e) {
      console.warn('无法从本地存储获取用户信息', e)
    }
  }
  
  // 默认头像
  return 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'
}

// 防抖函数
export function debounce(func, wait, immediate) {
  let timeout, args, context, timestamp, result

  const later = function() {
    const last = Date.now() - timestamp
    if (last < wait && last > 0) {
      timeout = setTimeout(later, wait - last)
    } else {
      timeout = null
      if (!immediate) {
        result = func.apply(context, args)
        if (!timeout) context = args = null
      }
    }
  }

  return function(...args) {
    context = this
    timestamp = Date.now()
    const callNow = immediate && !timeout
    if (!timeout) timeout = setTimeout(later, wait)
    if (callNow) {
      result = func.apply(context, args)
      context = args = null
    }
    return result
  }
} 