const config = require('./config')

// 默认头像
const DEFAULT_AVATAR = '/images/user-default.png'

// 将后端返回的相对路径图片转换为可访问的绝对URL
function resolveImageUrl(path) {
  if (!path) return DEFAULT_AVATAR
  if (path.indexOf('http') === 0) return path
  return config.baseURL.replace(/\/$/, '') + path
}

// 规范化用户信息：头像相对路径转绝对URL、统一 nickName/avatarUrl 字段
function normalizeUserInfo(userInfo) {
  if (!userInfo) return userInfo
  const result = { ...userInfo }

  // 统一头像字段并转绝对URL
  const rawAvatar = result.avatarUrl || result.avatar
  if (rawAvatar) {
    const abs = resolveImageUrl(rawAvatar)
    result.avatarUrl = abs
    result.avatar = abs
  }

  // 统一昵称字段
  if (!result.nickName && result.nickname) {
    result.nickName = result.nickname
  }

  return result
}

module.exports = { DEFAULT_AVATAR, normalizeUserInfo, resolveImageUrl }
