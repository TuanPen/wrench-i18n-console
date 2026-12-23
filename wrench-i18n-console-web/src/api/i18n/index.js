import request from '@/utils/requestI18n'

const BASE = '/api/v1/admin'

export function listNamespaces() {
  return request({ url: `${BASE}/namespaces`, method: 'get' })
}
export function saveNamespace(data) {
  return request({ url: `${BASE}/namespaces`, method: 'put', data })
}

export function listLocales() {
  return request({ url: `${BASE}/locales`, method: 'get' })
}
export function saveLocale(data) {
  return request({ url: `${BASE}/locales`, method: 'put', data })
}

export function listKeys(params) {
  return request({ url: `${BASE}/keys`, method: 'get', params })
}
export function getKey(id) {
  return request({ url: `${BASE}/keys/${id}`, method: 'get' })
}
export function saveKey(data) {
  return request({ url: `${BASE}/keys`, method: 'post', data })
}
export function upsertTranslation(id, locale, data) {
  return request({ url: `${BASE}/keys/${id}/translations/${locale}`, method: 'put', data })
}
export function reviewTranslation(id, locale) {
  return request({ url: `${BASE}/keys/${id}/translations/${locale}/review`, method: 'post' })
}
export function deprecateKey(id) {
  return request({ url: `${BASE}/keys/${id}/deprecate`, method: 'post' })
}

export function loadRules(scope = 'default') {
  return request({ url: `${BASE}/rules`, method: 'get', params: { scope } })
}
export function saveRules(data) {
  return request({ url: `${BASE}/rules`, method: 'put', data })
}

export function listMappingSets() {
  return request({ url: `${BASE}/mapping-sets`, method: 'get' })
}
export function saveMappingSet(data) {
  return request({ url: `${BASE}/mapping-sets`, method: 'put', data })
}
export function deleteMappingSet(id) {
  return request({ url: `${BASE}/mapping-sets/${id}`, method: 'delete' })
}

export function validateRelease() {
  return request({ url: `${BASE}/releases/validate`, method: 'post' })
}
export function publishRelease(note) {
  return request({ url: `${BASE}/releases/publish`, method: 'post', params: { note } })
}
export function listReleases() {
  return request({ url: `${BASE}/releases`, method: 'get' })
}
export function rollbackRelease(version) {
  return request({ url: `${BASE}/releases/${version}/rollback`, method: 'post' })
}
export function getPointer() {
  return request({ url: `${BASE}/pointer`, method: 'get' })
}
export function emergencyDisable() {
  return request({ url: `${BASE}/pointer/emergency-disable`, method: 'post' })
}
export function emergencyEnable() {
  return request({ url: `${BASE}/pointer/emergency-enable`, method: 'post' })
}
export function listAudits(limit = 100) {
  return request({ url: `${BASE}/audits`, method: 'get', params: { limit } })
}
