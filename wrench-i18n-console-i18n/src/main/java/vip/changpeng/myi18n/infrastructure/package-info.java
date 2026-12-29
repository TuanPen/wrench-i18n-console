/**
 * 基础设施层：严格遵循技能包包结构，禁止 persistent 包。
 * <ul>
 *   <li>adapter/repository：实现领域层 I{Xxx}Repository（本地数据访问）</li>
 *   <li>adapter/port：实现领域层 I{Xxx}Port（远程/外部能力）</li>
 *   <li>dao 与 dao/po：MyBatis DAO 与 PO（仅控制面使用）</li>
 *   <li>gateway 与 gateway/dto：HTTP 客户端与远程 DTO（快照拉取、产物上传到本地目录或 S3 兼容存储）</li>
 *   <li>redis：v1 不启用，仅保留包位置</li>
 *   <li>config：Spring Bean 配置（属性类、连接池、线程池）</li>
 * </ul>
 * <p>ADR 例外：BodyCodecPort（纯本地编解码库调用）、SnapshotCacheRepository（数据面本地磁盘缓存，自包含 NIO）。
 */
package vip.changpeng.myi18n.infrastructure;
