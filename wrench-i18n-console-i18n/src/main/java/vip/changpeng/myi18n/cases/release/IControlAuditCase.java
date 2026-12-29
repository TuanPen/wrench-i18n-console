package vip.changpeng.myi18n.cases.release;

/**
 * 配置变更审计记录：记录管理端写操作的操作人、对象与变更前后内容。
 */
public interface IControlAuditCase {

    void record(String targetType, String targetId, String action, Object before, Object after, String operator);
}
