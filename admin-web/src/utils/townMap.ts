export function normalizeCoordinates(value = '') {
  if (typeof value !== 'string') return ''
  const pair = value.trim().split(/[,，]/).map(part => part.trim())
  if (pair.length !== 2 || !pair.every(part => /^[-+]?\d+(?:\.\d+)?$/.test(part))) return ''
  const [longitude, latitude] = pair.map(Number)
  return Math.abs(longitude) <= 180 && Math.abs(latitude) <= 90 ? pair.join(',') : ''
}

export function mapLink(coordinates?: string, name = '') {
  const position = normalizeCoordinates(coordinates)
  return position ? 'https://uri.amap.com/marker?position=' + position + '&name=' + encodeURIComponent(name) : ''
}
