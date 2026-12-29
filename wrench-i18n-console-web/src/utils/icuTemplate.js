/**
 * ICU MessageFormat 子集解析、校验与渲染（与后端 MessageTemplateVO 规则保持一致，仅用于前端编辑与预览）。
 */

export const ICU_MAX_LENGTH = 1000
export const ICU_MAX_ARGUMENTS = 16
export const ICU_MAX_DEPTH = 4

const ARG_NAME = /^[A-Za-z_][A-Za-z0-9_]{0,31}$/
const PLURAL_CATEGORIES = new Set(['zero', 'one', 'two', 'few', 'many', 'other'])
const EXACT_NUMBER = /^[+-]?(\d+(\.\d*)?|\.\d+)([eE][+-]?\d+)?$/

const KIND_LABELS = {
  TEXT: '文本',
  NUMBER: '数字',
  DATE: '日期',
  TIME: '时间',
  PLURAL: '复数',
  SELECT: '选择',
  SELECT_ORDINAL: '序数'
}

export function kindLabel(kind) {
  return KIND_LABELS[kind] || kind
}

class TemplateParser {
  constructor(src) {
    this.src = src
    this.pos = 0
    this.specs = new Map()
    this.argOptions = new Map()
  }

  fail(message) {
    const err = new Error(message)
    err.index = this.pos
    throw err
  }

  parse() {
    const nodes = this.parseMessage(false, 0)
    const args = [...this.specs.entries()]
      .sort((a, b) => (a[0] < b[0] ? -1 : a[0] > b[0] ? 1 : 0))
      .map(([name, kind]) => ({ name, kind, selectors: this.argOptions.get(name) || [] }))
    const signature = args.map(a => `${a.name}:${a.kind}`).join(',')
    return { nodes, args, signature }
  }

  parseMessage(insideOption, depth) {
    const nodes = []
    let text = ''
    while (this.pos < this.src.length) {
      const c = this.src[this.pos]
      if (c === '\\') {
        this.pos++
        if (this.pos >= this.src.length) this.fail('转义符 \\ 末尾缺少字符')
        text += this.src[this.pos++]
      } else if (c === '{') {
        if (text) {
          nodes.push({ type: 'text', text })
          text = ''
        }
        nodes.push(this.parseArgument(depth))
      } else if (c === '}') {
        if (!insideOption) this.fail("多余的 '}'")
        if (text) nodes.push({ type: 'text', text })
        return nodes
      } else {
        text += c
        this.pos++
      }
    }
    if (insideOption) this.fail("缺少 '}'")
    if (text) nodes.push({ type: 'text', text })
    return nodes
  }

  parseArgument(depth) {
    this.pos++ // consume '{'
    let name = this.readUntil(',}').trim()
    if (!ARG_NAME.test(name)) this.fail(`参数名不合法 '${name}'，需匹配 [A-Za-z_][A-Za-z0-9_]{0,31}`)
    if (this.pos >= this.src.length) this.fail(`参数 '{${name}' 缺少结束的 '}'`)
    let c = this.src[this.pos]
    if (c === '}') {
      this.pos++
      this.register(name, 'TEXT')
      return { type: 'arg', name, kind: 'TEXT', style: null, options: [] }
    }
    if (c !== ',') this.fail(`参数 '${name}' 中出现意外字符 '${c}'`)
    this.pos++
    const typeToken = this.readUntil(',}').trim().toLowerCase()
    const kindMap = {
      number: 'NUMBER',
      date: 'DATE',
      time: 'TIME',
      plural: 'PLURAL',
      select: 'SELECT',
      selectordinal: 'SELECT_ORDINAL'
    }
    const kind = kindMap[typeToken]
    if (!kind) this.fail(`不支持的参数类型 '${typeToken}'`)
    if (this.pos >= this.src.length) this.fail(`参数 '{${name}' 缺少结束的 '}'`)
    c = this.src[this.pos]

    if (kind === 'NUMBER' || kind === 'DATE' || kind === 'TIME') {
      let style = null
      if (c === ',') {
        this.pos++
        const start = this.pos
        while (this.pos < this.src.length && this.src[this.pos] !== '}') {
          if (this.src[this.pos] === '{') this.fail(`参数 '${name}' 的格式中不能嵌套 '{'`)
          this.pos++
        }
        if (this.pos >= this.src.length) this.fail(`参数 '{${name}' 缺少结束的 '}'`)
        style = this.src.slice(start, this.pos).trim() || null
      } else if (c !== '}') {
        this.fail(`参数 '${name}' 中出现意外字符 '${c}'`)
      }
      this.pos++ // consume '}'
      this.register(name, kind)
      return { type: 'arg', name, kind, style, options: [] }
    }

    // plural / select / selectordinal
    if (c !== ',') this.fail(`参数 '${name}' 缺少分支定义`)
    this.pos++
    if (depth + 1 > ICU_MAX_DEPTH) this.fail(`参数 '${name}' 的嵌套层级超过 ${ICU_MAX_DEPTH} 层`)
    const options = []
    const selectors = new Set()
    let hasOther = false
    for (;;) {
      this.skipWhitespace()
      if (this.pos >= this.src.length) this.fail(`参数 '{${name}' 缺少结束的 '}'`)
      if (this.src[this.pos] === '}') {
        this.pos++
        break
      }
      const start = this.pos
      while (this.pos < this.src.length) {
        const ch = this.src[this.pos]
        if (/\s/.test(ch) || ch === '{' || ch === '}') break
        this.pos++
      }
      const selector = this.src.slice(start, this.pos)
      if (!selector) this.fail(`参数 '${name}' 缺少分支选择器`)
      this.validateSelector(kind, selector, name)
      this.skipWhitespace()
      if (this.pos >= this.src.length || this.src[this.pos] !== '{') {
        this.fail(`分支 '${selector}' 后缺少 '{'`)
      }
      this.pos++ // consume '{'
      const body = this.parseMessage(true, depth + 1)
      if (this.pos >= this.src.length || this.src[this.pos] !== '}') {
        this.fail(`分支 '${selector}' 缺少结束的 '}'`)
      }
      this.pos++ // consume '}'
      if (selectors.has(selector)) this.fail(`参数 '${name}' 的分支选择器 '${selector}' 重复`)
      selectors.add(selector)
      if (selector === 'other') hasOther = true
      options.push({ selector, body })
    }
    if (!options.length) this.fail(`参数 '${name}' 没有任何分支`)
    if (!hasOther) this.fail(`参数 '${name}' 必须包含 other 分支`)
    this.argOptions.set(name, options.map(o => o.selector))
    this.register(name, kind)
    return { type: 'arg', name, kind, style: null, options }
  }

  validateSelector(kind, selector, argName) {
    if (kind === 'SELECT') return
    if (selector.startsWith('=')) {
      if (selector.length < 2 || !EXACT_NUMBER.test(selector.slice(1))) {
        this.fail(`参数 '${argName}' 的精确值选择器 '${selector}' 不合法，应为 =数字`)
      }
      return
    }
    if (!PLURAL_CATEGORIES.has(selector)) {
      this.fail(`参数 '${argName}' 的复数选择器 '${selector}' 不支持，需使用 zero/one/two/few/many/other 或 =数字`)
    }
  }

  register(name, kind) {
    const existing = this.specs.get(name)
    if (existing && existing !== kind) {
      this.fail(`参数 '${name}' 同时被用作 ${kindLabel(existing)} 与 ${kindLabel(kind)}`)
    }
    if (!existing) {
      if (this.specs.size >= ICU_MAX_ARGUMENTS) this.fail(`参数个数超过 ${ICU_MAX_ARGUMENTS} 个`)
      this.specs.set(name, kind)
    }
  }

  readUntil(stopChars) {
    const start = this.pos
    while (this.pos < this.src.length && !stopChars.includes(this.src[this.pos])) this.pos++
    return this.src.slice(start, this.pos)
  }

  skipWhitespace() {
    while (this.pos < this.src.length && /\s/.test(this.src[this.pos])) this.pos++
  }
}

/**
 * 校验 ICU 模板。
 * @returns {{valid: boolean, error: {message: string, index: number}|null, signature: string, args: Array, ast: Array|null}}
 */
export function parseIcuTemplate(raw) {
  const src = raw == null ? '' : String(raw)
  if (src.length > ICU_MAX_LENGTH) {
    return {
      valid: false,
      error: { message: `模板长度 ${src.length} 超过 ${ICU_MAX_LENGTH} 字符`, index: ICU_MAX_LENGTH },
      signature: '',
      args: [],
      ast: null
    }
  }
  try {
    const parsed = new TemplateParser(src).parse()
    return { valid: true, error: null, signature: parsed.signature, args: parsed.args, ast: parsed.nodes }
  } catch (e) {
    return {
      valid: false,
      error: { message: e && e.message ? e.message : String(e), index: e && e.index != null ? e.index : 0 },
      signature: '',
      args: [],
      ast: null
    }
  }
}

export function validateIcuTemplate(raw) {
  return parseIcuTemplate(raw)
}

function formatNumber(num, style, locale) {
  const value = Number(num)
  if (!Number.isFinite(value)) throw new Error('参数不是有效数字')
  const loc = locale || 'zh-CN'
  if (!style) return new Intl.NumberFormat(loc).format(value)
  const key = style.toLowerCase()
  if (key === 'integer') return new Intl.NumberFormat(loc, { maximumFractionDigits: 0 }).format(value)
  if (key === 'percent') return new Intl.NumberFormat(loc, { style: 'percent' }).format(value)
  if (key === 'currency') return new Intl.NumberFormat(loc, { style: 'currency', currency: currencyOf(loc) }).format(value)
  return formatJavaDecimalPattern(value, style, loc)
}

function currencyOf(locale) {
  const region = String(locale).split(/[-_]/)[1]
  const map = { CN: 'CNY', US: 'USD', JP: 'JPY', GB: 'GBP', DE: 'EUR', FR: 'EUR', ES: 'EUR', KR: 'KRW' }
  return map[String(region || '').toUpperCase()] || 'USD'
}

function formatJavaDecimalPattern(value, pattern, locale) {
  let p = pattern
  let percent = false
  if (p.includes('%')) {
    percent = true
    p = p.replace(/%/g, '')
  }
  const negative = value < 0
  const n = Math.abs(percent ? value * 100 : value)
  const parts = p.split('.')
  const intPart = parts[0] || ''
  const decPart = parts[1] || ''
  const minInt = (intPart.match(/0/g) || []).length
  const minDec = (decPart.match(/0/g) || []).length
  const maxDec = decPart.replace(/[^0#]/g, '').length
  const useGrouping = intPart.includes(',')
  const fixed = n.toFixed(Math.min(maxDec, 8))
  let [i, d = ''] = fixed.split('.')
  if (minInt > i.length) i = i.padStart(minInt, '0')
  if (minDec > 0) d = d.padEnd(minDec, '0')
  while (d.length > minDec && d.endsWith('0')) d = d.slice(0, -1)
  if (useGrouping) {
    i = i.replace(/\B(?=(\d{3})+(?!\d))/g, ',')
  }
  let out = d ? `${i}.${d}` : i
  if (negative) out = '-' + out
  if (percent) out += '%'
  return out
}

function parseDateValue(value) {
  if (value instanceof Date) return value
  const s = String(value || '').trim()
  if (!s) throw new Error('日期/时间参数为空')
  const d = new Date(s)
  if (Number.isNaN(d.getTime())) throw new Error(`日期/时间参数无法解析：${s}`)
  return d
}

function formatJavaDatePattern(date, pattern) {
  const p = n => String(n).padStart(2, '0')
  const map = {
    yyyy: date.getFullYear(),
    yy: String(date.getFullYear()).slice(-2),
    MM: p(date.getMonth() + 1),
    M: date.getMonth() + 1,
    dd: p(date.getDate()),
    d: date.getDate(),
    HH: p(date.getHours()),
    H: date.getHours(),
    mm: p(date.getMinutes()),
    m: date.getMinutes(),
    ss: p(date.getSeconds()),
    s: date.getSeconds()
  }
  return pattern.replace(/yyyy|yy|MM|M|dd|d|HH|H|mm|m|ss|s/g, token => map[token])
}

function formatDateValue(value, style, locale, time) {
  const date = parseDateValue(value)
  const loc = locale || 'zh-CN'
  if (!style) style = 'medium'
  const key = String(style).toLowerCase()
  if (['short', 'medium', 'long', 'full'].includes(key)) {
    const opts = time ? { timeStyle: key } : { dateStyle: key }
    return new Intl.DateTimeFormat(loc, opts).format(date)
  }
  return formatJavaDatePattern(date, style)
}

function renderNodes(nodes, args, locale, pound) {
  let out = ''
  for (const node of nodes) {
    if (node.type === 'text') {
      out += pound == null ? node.text : node.text.replace(/#/g, new Intl.NumberFormat(locale || 'zh-CN').format(pound))
    } else {
      out += renderArg(node, args, locale, pound)
    }
  }
  return out
}

function findOption(arg, selector) {
  return (arg.options || []).find(o => o.selector === selector)
}

function renderOption(arg, selector, args, locale, pound) {
  const option = findOption(arg, selector) || findOption(arg, 'other')
  return renderNodes(option.body, args, locale, pound)
}

function renderArg(arg, args, locale, pound) {
  const raw = args[arg.name]
  const present = raw !== undefined && raw !== null && raw !== ''
  switch (arg.kind) {
    case 'TEXT':
      if (!present) throw new Error(`缺少参数 ${arg.name}`)
      return String(raw)
    case 'NUMBER':
      if (!present) throw new Error(`缺少参数 ${arg.name}`)
      return formatNumber(raw, arg.style, locale)
    case 'DATE':
      if (!present) throw new Error(`缺少参数 ${arg.name}`)
      return formatDateValue(raw, arg.style, locale, false)
    case 'TIME':
      if (!present) throw new Error(`缺少参数 ${arg.name}`)
      return formatDateValue(raw, arg.style, locale, true)
    case 'PLURAL':
    case 'SELECT_ORDINAL': {
      if (!present) return renderOption(arg, 'other', args, locale, null)
      const num = Number(raw)
      if (!Number.isFinite(num)) throw new Error(`参数 ${arg.name} 需要数字，当前值：${raw}`)
      for (const opt of arg.options || []) {
        if (opt.selector.startsWith('=')) {
          const exact = Number(opt.selector.slice(1))
          if (Number.isFinite(exact) && exact === num) {
            return renderOption(arg, opt.selector, args, locale, num)
          }
        }
      }
      const type = arg.kind === 'SELECT_ORDINAL' ? 'ordinal' : 'cardinal'
      const category = new Intl.PluralRules(locale || 'zh-CN', { type }).select(num)
      const selector = findOption(arg, category) ? category : 'other'
      return renderOption(arg, selector, args, locale, num)
    }
    case 'SELECT': {
      const selector = present ? String(raw) : 'other'
      const option = findOption(arg, selector) || findOption(arg, 'other')
      return renderNodes(option.body, args, locale, pound)
    }
    default:
      throw new Error(`不支持的参数类型 ${arg.kind}`)
  }
}

/** 按参数种类生成默认预览值 */
export function defaultPreviewValue(arg) {
  switch (arg.kind) {
    case 'NUMBER':
      return '1234.5'
    case 'DATE':
      return '2026-12-22T09:30:00'
    case 'TIME':
      return '2026-12-22T09:30:00'
    case 'PLURAL':
    case 'SELECT_ORDINAL':
      return '3'
    case 'SELECT':
      return (arg.selectors || []).find(s => s !== 'other') || 'other'
    default:
      return '示例文本'
  }
}

/** 渲染预览；返回 {text} 或 {error} */
export function renderIcuPreview(parsed, values, locale) {
  if (!parsed || !parsed.valid || !parsed.ast) return { error: parsed && parsed.error ? parsed.error.message : '模板无效' }
  try {
    return { text: renderNodes(parsed.ast, values || {}, locale || 'zh-CN', null) }
  } catch (e) {
    return { error: e && e.message ? e.message : String(e) }
  }
}
