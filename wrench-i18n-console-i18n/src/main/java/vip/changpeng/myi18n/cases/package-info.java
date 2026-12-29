/**
 * 用例层：编排领域服务与仓储接口，管理事务边界；不直接访问基础设施实现。
 * <ul>
 *   <li>catalog：IKeyCase / ILocaleRegistryCase / INamespaceCase</li>
 *   <li>policy：IRuleCase / IMappingCase</li>
 *   <li>release：IReleaseCase（校验 → 构建 → 落产物 → 指针 CAS → 审计；回滚；应急总闸）</li>
 *   <li>runtime：ITransformCase / ILocaleResolveCase / ISnapshotSyncCase</li>
 * </ul>
 */
package vip.changpeng.myi18n.cases;
