/**
 * 触发层：HTTP Controller 与 Job。只做参数绑定、校验、调用 Case、封装响应，不含业务逻辑。
 * <p>包边界（按运行进程划分）：
 * <ul>
 *   <li>http.admin / http.distribution、job 的清理任务 → 控制面（由独立控制台项目装配）</li>
 *   <li>http.inner / http.proxy、job 的快照轮询任务 → 数据面（sidecar-app）</li>
 * </ul>
 * 代理入口 {@code http.proxy} 仅在 sidecar-app 中启用。
 */
package vip.changpeng.myi18n.trigger;
