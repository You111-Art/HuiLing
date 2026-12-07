const { test } = require('node:test')
const assert = require('node:assert/strict')
const fs = require('node:fs')
const path = require('node:path')
const zlib = require('node:zlib')

const root = path.join(__dirname, '..')
const source = file => fs.readFileSync(path.join(root, file), 'utf8')

// WOFF2 的已知表标签顺序，用于解析子集字体。
const knownTags = ['cmap', 'head', 'hhea', 'hmtx', 'maxp', 'name', 'OS/2', 'post', 'cvt ', 'fpgm',
  'glyf', 'loca', 'prep', 'CFF ', 'VORG', 'EBDT', 'EBLC', 'gasp', 'hdmx', 'kern', 'LTSH', 'PCLT',
  'VDMX', 'vhea', 'vmtx', 'BASE', 'GDEF', 'GPOS', 'GSUB', 'EBSC', 'JSTF', 'MATH', 'CBDT', 'CBLC',
  'COLR', 'CPAL', 'SVG ', 'sbix', 'acnt', 'avar', 'bdat', 'bloc', 'bsln', 'cvar', 'fdsc', 'feat',
  'fmtx', 'fvar', 'gvar', 'hsty', 'just', 'lcar', 'mort', 'morx', 'opbd', 'prop', 'trak', 'Zapf',
  'Silf', 'Glat', 'Gloc', 'Feat', 'Sill']

function readBase128(buffer, position) {
  let value = 0
  for (let index = 0; index < 5; index++) {
    const byte = buffer[position++]
    value = (value << 7) | (byte & 0x7f)
    if (!(byte & 0x80)) return [value, position]
  }
  throw new Error('无效的 WOFF2 表长度')
}

function woff2Tables(buffer) {
  assert.equal(buffer.toString('ascii', 0, 4), 'wOF2', '内嵌字体应为 WOFF2')
  const totalCompressedSize = buffer.readUInt32BE(24)
  let position = 48
  const entries = []
  for (let index = 0; index < buffer.readUInt16BE(12); index++) {
    const flags = buffer[position++]
    const tagIndex = flags & 0x3f
    const transformVersion = (flags >> 6) & 0x03
    let tag = knownTags[tagIndex]
    if (tagIndex === 63) {
      tag = buffer.toString('ascii', position, position + 4)
      position += 4
    }
    let originalLength
    ;[originalLength, position] = readBase128(buffer, position)
    const transformed = tag === 'glyf' || tag === 'loca' ? transformVersion === 0 : transformVersion !== 0
    let length = originalLength
    if (transformed) [length, position] = readBase128(buffer, position)
    entries.push({ tag, length })
  }
  const raw = zlib.brotliDecompressSync(buffer.subarray(position, position + totalCompressedSize))
  const tables = {}
  let offset = 0
  for (const entry of entries) {
    tables[entry.tag] = raw.subarray(offset, offset + entry.length)
    offset += entry.length
  }
  return tables
}

function cmapCodePoints(cmap) {
  const points = new Set()
  for (let index = 0; index < cmap.readUInt16BE(2); index++) {
    const offset = cmap.readUInt32BE(8 + index * 8)
    const format = cmap.readUInt16BE(offset)
    if (format === 4) {
      const segmentCount = cmap.readUInt16BE(offset + 6) / 2
      for (let segment = 0; segment < segmentCount; segment++) {
        const end = cmap.readUInt16BE(offset + 14 + segment * 2)
        const start = cmap.readUInt16BE(offset + 16 + segmentCount * 2 + segment * 2)
        for (let code = start; code <= end && code !== 0xffff; code++) points.add(code)
      }
    } else if (format === 12) {
      const groupCount = cmap.readUInt32BE(offset + 12)
      for (let group = 0; group < groupCount; group++) {
        const start = cmap.readUInt32BE(offset + 16 + group * 12)
        const end = cmap.readUInt32BE(offset + 20 + group * 12)
        for (let code = start; code <= end; code++) points.add(code)
      }
    }
  }
  return points
}

function headingGlyphs() {
  const wxss = source('styles/home-heading-font.wxss')
  const base64 = wxss.match(/base64,([A-Za-z0-9+/=]+)/)
  assert.ok(base64, '首页标题字体应以内嵌 base64 提供')
  return cmapCodePoints(woff2Tables(Buffer.from(base64[1], 'base64')).cmap)
}

test('首页标题子集字体覆盖所有标题文字', () => {
  const glyphs = headingGlyphs()
  const wxml = source('pages/index/index.wxml')
  const titles = Array.from(wxml.matchAll(/<view class="(?:panel-title|subheading|search-results-title)">([^<]+)<\/view>/g), match => match[1])
  assert.deepEqual(titles, ['搜索结果', '快捷服务', '广告位', '便民导航', '其他服务', '政策速递'])
  for (const title of titles) {
    for (const char of title) {
      assert.ok(glyphs.has(char.codePointAt(0)),
        '标题“' + title + '”的字形“' + char + '”不在内嵌子集字体中，会回退成系统字体，与其他标题不一致')
    }
  }
})

test('便民导航标题复用统一的标题字体，没有单独覆盖', () => {
  const wxss = source('pages/index/index.wxss')
  assert.match(wxss, /\.panel-title, \.subheading, \.search-results-title\s*\{[^}]*font-family:\s*"Home Heading Sans"/)
  for (const rule of wxss.matchAll(/\.quick-section[^{]*\{([^}]*)\}/g)) {
    assert.doesNotMatch(rule[1], /(?:^|[;\s])font(?:-family|-size|-weight)?\s*:/,
      '便民导航区块不应单独设置字体，标题统一使用 .panel-title')
  }
})
