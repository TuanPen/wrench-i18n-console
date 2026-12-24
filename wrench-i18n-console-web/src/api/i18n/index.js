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
export function getReleaseDiff(from, to) {
  return request({ url: `${BASE}/releases/diff`, method: 'get', params: { from, to } })
}
export function emergencyDisable(reason) {
  return request({ url: `${BASE}/pointer/emergency-disable`, method: 'post', params: { reason } })
}
export function emergencyEnable(reason) {
  return request({ url: `${BASE}/pointer/emergency-enable`, method: 'post', params: { reason } })
}
export function listAudits(limit = 100) {
  return request({ url: `${BASE}/audits`, method: 'get', params: { limit } })
}

export function exportKeys(params) {
  return request({ url: `${BASE}/keys/export`, method: 'get', params, responseType: 'blob' })
}

export function importKeys(file, overwrite = false) {
  const form = new FormData()
  form.append('file', file)
  return request({ url: `${BASE}/keys/import`, method: 'post', params: { overwrite }, data: form })
}

export function batchReviewTranslations(ids, locale) {
  return request({ url: `${BASE}/keys/batch/review`, method: 'post', data: { ids, locale } })
}

export function batchDeprecateKeys(ids) {
  return request({ url: `${BASE}/keys/batch/deprecate`, method: 'post', data: { ids } })
}

export function copyTranslations(ids, fromLocale, toLocale) {
  return request({ url: `${BASE}/keys/batch/copy-translations`, method: 'post', data: { ids, fromLocale, toLocale } })
}

export function listMissingKeys(params) {
  return request({ url: `${BASE}/missing-keys`, method: 'get', params })
}

export function simulateTransform(data) {
  return request({ url: `${BASE}/simulate`, method: 'post', data, timeout: 15000 })
}

export function listSimulateSamples() {
  return request({ url: `${BASE}/simulate/samples`, method: 'get' })
}

export function saveSimulateSample(data) {
  return request({ url: `${BASE}/simulate/samples`, method: 'post', data })
}

export function deleteSimulateSample(id) {
  return request({ url: `${BASE}/simulate/samples/${id}`, method: 'delete' })
}
