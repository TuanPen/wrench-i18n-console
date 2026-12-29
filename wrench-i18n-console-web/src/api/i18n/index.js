import request from '@/utils/requestI18n'

const BASE = '/api/v1/admin'

export function listNamespaces() {
  return request({ url: `${BASE}/namespaces`, method: 'get' })
}
export function createNamespace(data) {
  return request({ url: `${BASE}/namespaces`, method: 'post', data })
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

export function validateRelease(scope) {
  return request({ url: `${BASE}/releases/validate`, method: 'post', params: { scope } })
}
export function publishRelease(note, approvalId, scope) {
  return request({ url: `${BASE}/releases/publish`, method: 'post', params: { note, approvalId, scope } })
}
export function listReleases(scope) {
  return request({ url: `${BASE}/releases`, method: 'get', params: { scope } })
}
export function rollbackRelease(version, reason, scope) {
  return request({ url: `${BASE}/releases/${version}/rollback`, method: 'post', params: { reason, scope } })
}
export function getPointer(scope) {
  return request({ url: `${BASE}/pointer`, method: 'get', params: { scope } })
}
export function getReleaseDiff(from, to, scope) {
  return request({ url: `${BASE}/releases/diff`, method: 'get', params: { from, to, scope } })
}
export function getDraftDiff(from, scope) {
  return request({ url: `${BASE}/releases/draft-diff`, method: 'get', params: { from, scope } })
}
export function getPointerStatus(scope) {
  return request({ url: `${BASE}/pointer/status`, method: 'get', params: { scope } })
}
export function listApprovals(limit = 50, scope) {
  return request({ url: `${BASE}/releases/approvals`, method: 'get', params: { limit, scope } })
}
export function submitApproval(note, publishAt, scope) {
  return request({ url: `${BASE}/releases/approvals`, method: 'post', params: { note, publishAt, scope } })
}
export function approveApproval(id, note) {
  return request({ url: `${BASE}/releases/approvals/${id}/approve`, method: 'post', params: { note } })
}
export function rejectApproval(id, note) {
  return request({ url: `${BASE}/releases/approvals/${id}/reject`, method: 'post', params: { note } })
}
export function cancelApproval(id) {
  return request({ url: `${BASE}/releases/approvals/${id}/cancel`, method: 'post' })
}
export function emergencyDisable(reason, until, scope) {
  return request({ url: `${BASE}/pointer/emergency-disable`, method: 'post', params: { reason, until, scope } })
}
export function emergencyEnable(scope) {
  return request({ url: `${BASE}/pointer/emergency-enable`, method: 'post', params: { scope } })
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

export function listScopes() {
  return request({ url: `${BASE}/scopes`, method: 'get' })
}
export function saveScope(data) {
  return request({ url: `${BASE}/scopes`, method: 'put', data })
}
export function deleteScope(scope) {
  return request({ url: `${BASE}/scopes/${scope}`, method: 'delete' })
}

export function exportKeyConstants(params) {
  return request({ url: `${BASE}/keys/constants`, method: 'get', params, responseType: 'blob' })
}

export function listGlossary(params) {
  return request({ url: `${BASE}/collab/glossary`, method: 'get', params })
}
export function saveGlossaryTerm(data) {
  return request({ url: `${BASE}/collab/glossary`, method: 'put', data })
}
export function deleteGlossaryTerm(id) {
  return request({ url: `${BASE}/collab/glossary/${id}`, method: 'delete' })
}
export function searchMemory(params) {
  return request({ url: `${BASE}/collab/memory`, method: 'get', params })
}
export function machineTranslate(data) {
  return request({ url: `${BASE}/collab/mt`, method: 'post', data })
}
export function listReviewTasks(params) {
  return request({ url: `${BASE}/collab/review-tasks`, method: 'get', params })
}
export function getReviewTaskStats() {
  return request({ url: `${BASE}/collab/review-tasks/stats`, method: 'get' })
}
export function createReviewTask(data) {
  return request({ url: `${BASE}/collab/review-tasks`, method: 'post', data })
}
export function completeReviewTask(id) {
  return request({ url: `${BASE}/collab/review-tasks/${id}/complete`, method: 'post' })
}
export function cancelReviewTask(id) {
  return request({ url: `${BASE}/collab/review-tasks/${id}/cancel`, method: 'post' })
}

export function listMessages(params) {
  return request({ url: `${BASE}/collab/messages`, method: 'get', params })
}
export function getUnreadMessageCount() {
  return request({ url: `${BASE}/collab/messages/unread-count`, method: 'get' })
}
export function markMessageRead(id) {
  return request({ url: `${BASE}/collab/messages/${id}/read`, method: 'post' })
}
export function markAllMessagesRead() {
  return request({ url: `${BASE}/collab/messages/read-all`, method: 'post' })
}

export function getDashboardOverview(scope) {
  return request({ url: `${BASE}/dashboard/overview`, method: 'get', params: { scope } })
}
