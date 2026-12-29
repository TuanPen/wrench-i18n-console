package vip.changpeng.myi18n.infrastructure.adapter.repository.control;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;
import vip.changpeng.myi18n.domain.release.adapter.repository.IReleaseRepository;
import vip.changpeng.myi18n.domain.release.model.aggregate.ReleaseAggregate;
import vip.changpeng.myi18n.domain.release.model.valobj.ReleaseStatusEnumVO;
import vip.changpeng.myi18n.domain.release.model.valobj.ShardRefVO;
import vip.changpeng.myi18n.infrastructure.dao.IReleaseDao;
import vip.changpeng.myi18n.infrastructure.dao.IReleaseShardDao;
import vip.changpeng.myi18n.infrastructure.dao.po.ReleasePO;
import vip.changpeng.myi18n.infrastructure.dao.po.ReleaseShardPO;
import vip.changpeng.myi18n.types.enums.ResponseCode;
import vip.changpeng.myi18n.types.exception.AppException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class ReleaseRepository implements IReleaseRepository {

    @Resource
    private IReleaseDao releaseDao;
    @Resource
    private IReleaseShardDao releaseShardDao;
    @Resource
    private ObjectMapper objectMapper;

    @Override
    public long createBuilding(String scope, String createdBy, String note) {
        for (int attempt = 0; attempt < 3; attempt++) {
            Long max = releaseDao.selectMaxVersion();
            long version = (max == null ? 0L : max) + 1;
            try {
                releaseDao.insert(ReleasePO.builder()
                        .version(version)
                        .scope(scope == null || scope.isBlank() ? "default" : scope)
                        .status(ReleaseStatusEnumVO.BUILDING.name())
                        .manifestChecksum("")
                        .shardCount(0)
                        .keyCount(0)
                        .createdBy(createdBy == null ? "" : createdBy)
                        .createTime(LocalDateTime.now())
                        .note(note == null ? "" : note)
                        .build());
                return version;
            } catch (DuplicateKeyException e) {
                // 版本号被并发占用，重试
            }
        }
        throw new AppException(ResponseCode.RELEASE_BUILD_FAILED, "cannot allocate release version");
    }

    @Override
    public void markReady(long version, String manifestChecksum, int shardCount, int keyCount, String summaryJson) {
        releaseDao.updateStatus(ReleasePO.builder()
                .version(version)
                .status(ReleaseStatusEnumVO.READY.name())
                .manifestChecksum(manifestChecksum == null ? "" : manifestChecksum)
                .shardCount(shardCount)
                .keyCount(keyCount)
                .summaryJson(jsonOrNull(summaryJson))
                .build());
    }

    @Override
    public void markFailed(long version, String errorMessage) {
        String summary;
        try {
            summary = objectMapper.writeValueAsString(Map.of("error", errorMessage == null ? "" : errorMessage));
        } catch (Exception e) {
            summary = null;
        }
        releaseDao.updateStatus(ReleasePO.builder()
                .version(version)
                .status(ReleaseStatusEnumVO.FAILED.name())
                .manifestChecksum("")
                .shardCount(0)
                .keyCount(0)
                .summaryJson(summary)
                .build());
    }

    @Override
    public void saveShards(long version, List<ShardRefVO> shards) {
        if (shards == null || shards.isEmpty()) {
            return;
        }
        List<ReleaseShardPO> list = new ArrayList<>(shards.size());
        for (ShardRefVO s : shards) {
            list.add(ReleaseShardPO.builder()
                    .version(version)
                    .namespace(s.getNamespace())
                    .locale(s.getLocale())
                    .bucket(s.getBucket())
                    .sha256(s.getSha256())
                    .keyCount(s.getKeyCount())
                    .sizeBytes(s.getSizeBytes())
                    .build());
        }
        releaseShardDao.batchInsert(list);
    }

    @Override
    public Optional<ReleaseAggregate> findByVersion(long version) {
        ReleasePO po = releaseDao.selectByVersion(version);
        return po == null ? Optional.empty() : Optional.of(toAggregate(po));
    }

    @Override
    public List<ReleaseAggregate> list(String scope) {
        List<ReleaseAggregate> list = new ArrayList<>();
        for (ReleasePO po : releaseDao.selectAllByScope(scope == null || scope.isBlank() ? "default" : scope)) {
            list.add(toAggregate(po));
        }
        return list;
    }

    @Override
    public List<ReleaseAggregate> listReady() {
        List<ReleaseAggregate> list = new ArrayList<>();
        for (ReleasePO po : releaseDao.selectReady()) {
            list.add(toAggregate(po));
        }
        return list;
    }

    @Override
    public List<ShardRefVO> listShards(long version) {
        List<ShardRefVO> list = new ArrayList<>();
        for (ReleaseShardPO po : releaseShardDao.selectByVersion(version)) {
            list.add(ShardRefVO.builder()
                    .namespace(po.getNamespace())
                    .locale(po.getLocale())
                    .bucket(po.getBucket())
                    .sha256(po.getSha256())
                    .keyCount(po.getKeyCount())
                    .sizeBytes(po.getSizeBytes())
                    .encoding("gzip")
                    .build());
        }
        return list;
    }

    private ReleaseAggregate toAggregate(ReleasePO po) {
        return ReleaseAggregate.builder()
                .version(po.getVersion())
                .scope(po.getScope())
                .status(ReleaseStatusEnumVO.valueOf(po.getStatus()))
                .manifestChecksum(po.getManifestChecksum() == null ? "" : po.getManifestChecksum())
                .shardCount(po.getShardCount() == null ? 0 : po.getShardCount())
                .keyCount(po.getKeyCount() == null ? 0 : po.getKeyCount())
                .summaryJson(po.getSummaryJson())
                .createdBy(po.getCreatedBy())
                .createTime(po.getCreateTime())
                .note(po.getNote() == null ? "" : po.getNote())
                .build();
    }

    private String jsonOrNull(String raw) {
        if (raw == null) {
            return null;
        }
        try {
            objectMapper.readTree(raw);
            return raw;
        } catch (Exception e) {
            try {
                return objectMapper.writeValueAsString(raw);
            } catch (Exception ex) {
                return null;
            }
        }
    }
}
