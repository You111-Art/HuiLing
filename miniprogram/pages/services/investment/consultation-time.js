// Display server timestamps in Beijing time, including on devices in other timezones.
module.exports = function formatTime(value) {
  if (!value) return '暂无时间'
  let source = String(value).trim().replace(' ', 'T')
  if (!/([zZ]|[+-]\d{2}:?\d{2})$/.test(source)) source += '+08:00'
  const timestamp = Date.parse(source)
  if (!Number.isFinite(timestamp)) return '暂无时间'
  const date = new Date(timestamp + 8 * 60 * 60 * 1000)
  const pad = number => String(number).padStart(2, '0')
  return `${date.getUTCFullYear()}-${pad(date.getUTCMonth() + 1)}-${pad(date.getUTCDate())} ${pad(date.getUTCHours())}:${pad(date.getUTCMinutes())}:${pad(date.getUTCSeconds())}`
}
