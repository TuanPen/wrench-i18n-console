package vip.changpeng.myi18n.domain.release.adapter.repository;

import vip.changpeng.myi18n.domain.release.model.aggregate.ActivePointerAggregate;

import java.util.Optional;

public interface IActivePointerRepository {

    Optional<ActivePointerAggregate> find(String scope);

    /** 仅当当前 activeVersion 等于期望值时切换，返回是否成功 */
    /** 作用域首次创建时初始化指针行 */
    void createIfAbsent(String scope, String operator);

    boolean compareAndSet(String scope, long expectedActiveVersion, long newActiveVersion, String operator);

    boolean setEmergency(String scope, boolean disabled, String reason, java.time.LocalDateTime until, String operator);
}
