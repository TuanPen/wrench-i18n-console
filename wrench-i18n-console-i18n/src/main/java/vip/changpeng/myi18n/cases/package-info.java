/**
 * 用例层：编排领域服务与仓储接口，管理事务边界；不直接访问基础设施实现。
 * <ul>
 *   <li>catalog：IKeyCase / ILocaleRegistryCase / INamespaceCase</li>
 *   <li>collab：ICollabCase（术语库、翻译记忆、机翻、审校任务与站内消息）</li>
 *   <li>policy：IRuleCase / IMappingCase</li>
 *   <li>release：IReleaseCase（校验、构建、指针切换、回滚、审批与应急）、作用域与分发、审计、缺失词条统计、转换模拟</li>
 * </ul>
 */
package vip.changpeng.myi18n.cases;
