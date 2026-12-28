/**
 * 通用js方法封装处理
 * Copyright (c) 2026 Wrench i18n
 */

// 北京时间 UTC+8，IANA 时区库中对应 Asia/Shanghai
const BEIJING_TIME_ZONE = 'Asia/Shanghai'

function pad2(value) {
  return value < 10 ? '0' + value : String(value)
}

// 无时区串按北京时间原样取字段；带时区/时间戳统一换算到北京时间
function beijingParts(time) {
  if (time === null || time === undefined || time === '') return null
  if (typeof time === 'string') {
    const text = time.trim()
    const local = /^(\d{4})[-/](\d{1,2})[-/](\d{1,2})(?:[T ](\d{1,2}):(\d{2})(?::(\d{1,2}))?)?(?:\.\d+)?$/.exec(text)
    if (local) {
      const y = Number(local[1])
      const m = Number(local[2])
      const d = Number(local[3])
      return {
        y, m, d,
        h: local[4] ? Number(local[4]) : 0,
        i: local[5] ? Number(local[5]) : 0,
        s: local[6] ? Number(local[6]) : 0,
        dateOnly: !local[4],
        weekday: new Date(Date.UTC(y, m - 1, d)).getUTCDay()
      }
    }
  }
  let ms
  if (typeof time === 'number') {
    ms = time < 1e12 ? time * 1000 : time
  } else if (typeof time === 'string' && /^\d+$/.test(time.trim())) {
    const n = Number(time.trim())
    ms = n < 1e12 ? n * 1000 : n
  } else if (time instanceof Date) {
    ms = time.getTime()
  } else {
    ms = new Date(time).getTime()
  }
  const date = new Date(ms)
  if (isNaN(date.getTime())) return null
  const map = {}
  new Intl.DateTimeFormat('en-US', {
    timeZone: BEIJING_TIME_ZONE,
    year: 'numeric', month: '2-digit', day: '2-digit',
    hour: '2-digit', minute: '2-digit', second: '2-digit',
    hour12: false, weekday: 'short'
  }).formatToParts(date).forEach(part => { map[part.type] = part.value })
  const weekdayMap = { Sun: 0, Mon: 1, Tue: 2, Wed: 3, Thu: 4, Fri: 5, Sat: 6 }
  return {
    y: Number(map.year),
    m: Number(map.month),
    d: Number(map.day),
    h: map.hour === '24' ? 0 : Number(map.hour),
    i: Number(map.minute),
    s: Number(map.second),
    dateOnly: false,
    weekday: weekdayMap[map.weekday] || 0
  }
}

// 统一按北京时间格式化，默认 YYYY-MM-DD HH:mm:ss（纯日期只显示日期）
export function formatBeijingTime(time, pattern) {
  const parts = beijingParts(time)
  if (!parts) return ''
  const format = pattern || (parts.dateOnly ? '{y}-{m}-{d}' : '{y}-{m}-{d} {h}:{i}:{s}')
  return format.replace(/{(y|m|d|h|i|s|a)+}/g, (result, key) => {
    if (key === 'a') return ['日', '一', '二', '三', '四', '五', '六'][parts.weekday]
    let value = parts[key]
    if (key !== 'y' && result.length > 1) value = pad2(value)
    return String(value)
  })
}

// 转成绝对毫秒时间戳，用于倒计时等场景
export function parseBeijingTimestamp(value) {
  if (value === null || value === undefined || value === '') return 0
  if (typeof value === 'string') {
    const text = value.trim()
    const local = /^(\d{4})[-/](\d{1,2})[-/](\d{1,2})(?:[T ](\d{1,2}):(\d{2})(?::(\d{1,2}))?)?(?:\.\d+)?$/.exec(text)
    if (local) {
      return Date.UTC(Number(local[1]), Number(local[2]) - 1, Number(local[3]),
        local[4] ? Number(local[4]) : 0, local[5] ? Number(local[5]) : 0, local[6] ? Number(local[6]) : 0) - 8 * 3600 * 1000
    }
    if (/^\d+$/.test(text)) {
      const n = Number(text)
      return n < 1e12 ? n * 1000 : n
    }
  }
  if (typeof value === 'number') return value < 1e12 ? value * 1000 : value
  const ts = new Date(value).getTime()
  return isNaN(ts) ? 0 : ts
}

// 日期格式化（兼容旧调用，统一按北京时间输出）
export function parseTime(time, pattern) {
  if (arguments.length === 0 || !time) {
    return null
  }
  return formatBeijingTime(time, pattern) || null
}

// 表单重置
export function resetForm(refName) {
  if (this.$refs[refName]) {
    this.$refs[refName].resetFields()
  }
}

// 添加日期范围
export function addDateRange(params, dateRange, propName) {
  let search = params
  search.params = typeof (search.params) === 'object' && search.params !== null && !Array.isArray(search.params) ? search.params : {}
  dateRange = Array.isArray(dateRange) ? dateRange : []
  if (typeof (propName) === 'undefined') {
    search.params['beginTime'] = dateRange[0]
    search.params['endTime'] = dateRange[1]
  } else {
    search.params['begin' + propName] = dateRange[0]
    search.params['end' + propName] = dateRange[1]
  }
  return search
}

// 回显数据字典
export function selectDictLabel(datas, value) {
  if (value === undefined) {
    return ""
  }
  const actions = []
  Object.keys(datas).some((key) => {
    if (datas[key].value == ('' + value)) {
      actions.push(datas[key].label)
      return true
    }
  })
  if (actions.length === 0) {
    actions.push(value)
  }
  return actions.join('')
}

// 回显数据字典（字符串、数组）
export function selectDictLabels(datas, value, separator) {
  if (value === undefined || value.length ===0) {
    return ""
  }
  if (Array.isArray(value)) {
    value = value.join(",")
  }
  const actions = []
  const currentSeparator = undefined === separator ? "," : separator
  const temp = value.split(currentSeparator)
  Object.keys(value.split(currentSeparator)).some((val) => {
    let match = false
    Object.keys(datas).some((key) => {
      if (datas[key].value == ('' + temp[val])) {
        actions.push(datas[key].label + currentSeparator)
        match = true
      }
    })
    if (!match) {
      actions.push(temp[val] + currentSeparator)
    }
  })
  return actions.join('').substring(0, actions.join('').length - 1)
}

// 字符串格式化(%s )
export function sprintf(str) {
  let flag = true, i = 1
  str = str.replace(/%s/g, function () {
    const arg = args[i++]
    if (typeof arg === 'undefined') {
      flag = false
      return ''
    }
    return arg
  })
  return flag ? str : ''
}

// 转换字符串，undefined,null等转化为""
export function parseStrEmpty(str) {
  if (!str || str == "undefined" || str == "null") {
    return ""
  }
  return str
}

// 数据合并
export function mergeRecursive(source, target) {
  for (const p in target) {
    try {
      if (target[p].constructor == Object) {
        source[p] = mergeRecursive(source[p], target[p])
      } else {
        source[p] = target[p]
      }
    } catch (e) {
      source[p] = target[p]
    }
  }
  return source
}

/**
 * 构造树型结构数据
 * @param {*} data 数据源
 * @param {*} id id字段 默认 'id'
 * @param {*} parentId 父节点字段 默认 'parentId'
 * @param {*} children 孩子节点字段 默认 'children'
 */
export function handleTree(data, id, parentId, children) {
  const config = {
    id: id || 'id',
    parentId: parentId || 'parentId',
    childrenList: children || 'children'
  }

  const childrenListMap = {}
  const tree = []
  for (const d of data) {
    const id = d[config.id]
    childrenListMap[id] = d
    if (!d[config.childrenList]) {
      d[config.childrenList] = []
    }
  }

  for (const d of data) {
    const parentId = d[config.parentId]
    const parentObj = childrenListMap[parentId]
    if (!parentObj) {
      tree.push(d)
    } else {
      parentObj[config.childrenList].push(d)
    }
  }
  return tree
}

/**
* 参数处理
* @param {*} params  参数
*/
export function tansParams(params) {
  let result = ''
  for (const propName of Object.keys(params)) {
    const value = params[propName]
    const part = encodeURIComponent(propName) + "="
    if (value !== null && value !== "" && typeof (value) !== "undefined") {
      if (typeof value === 'object') {
        for (const key of Object.keys(value)) {
          if (value[key] !== null && value[key] !== "" && typeof (value[key]) !== 'undefined') {
            const params = propName + '[' + key + ']'
            const subPart = encodeURIComponent(params) + "="
            result += subPart + encodeURIComponent(value[key]) + "&"
          }
        }
      } else {
        result += part + encodeURIComponent(value) + "&"
      }
    }
  }
  return result
}

// 返回项目路径
export function getNormalPath(p) {
  if (p.length === 0 || !p || p == 'undefined') {
    return p
  }
  let res = p.replace('//', '/')
  if (res[res.length - 1] === '/') {
    return res.slice(0, res.length - 1)
  }
  return res
}

// 验证是否为blob格式
export function blobValidate(data) {
  return data.type !== 'application/json'
}
