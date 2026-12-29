package vip.changpeng.myi18n.domain.release.adapter.repository;

import vip.changpeng.myi18n.domain.release.model.aggregate.ReleaseAggregate;
import vip.changpeng.myi18n.domain.release.model.valobj.ShardRefVO;

import java.util.List;
import java.util.Optional;

public interface IReleaseRepository {

    /** 创建 BUILDING 版本行并返回版本号 */
    long createBuilding(String scope, String createdBy, String note);

    void markReady(long version, String manifestChecksum, int shardCount, int keyCount, String summaryJson);

    void markFailed(long version, String summaryJson);

    void saveShards(long version, List<ShardRefVO> shards);

    Optional<ReleaseAggregate> findByVersion(long version);

    List<ReleaseAggregate> list(String scope);

    List<ReleaseAggregate> listReady();

    List<ShardRefVO> listShards(long version);
}
