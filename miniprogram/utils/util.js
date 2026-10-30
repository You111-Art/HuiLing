const formatTime = date => {
  const year = date.getFullYear()
  const month = date.getMonth() + 1
  const day = date.getDate()
  const hour = date.getHours()
  const minute = date.getMinutes()
  const second = date.getSeconds()

  return (
    [year, month, day].map(formatNumber).join('/') +
    ' ' +
    [hour, minute, second].map(formatNumber).join(':')
  )
}

const formatNumber = n => {
  const s = n.toString()
  return s[1] ? s : '0' + s
}

// 格式化货币
const formatCurrency = (amount, currency = '¥') => {
  return currency + parseFloat(amount).toFixed(2)
}

// 格式化手机号
const formatPhone = phone => {
  return phone.replace(/(\d{3})(\d{4})(\d{4})/, '$1****$3')
}

// 获取距离描述
const getDistanceText = distance => {
  if (distance < 1000) {
    return distance + 'm'
  } else {
    return (distance / 1000).toFixed(1) + 'km'
  }
}

module.exports = {
  formatTime,
  formatCurrency,
  formatPhone,
  getDistanceText
}