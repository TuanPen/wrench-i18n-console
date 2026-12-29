package vip.changpeng.myi18n.infrastructure.adapter.repository.control;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Repository;
import vip.changpeng.myi18n.domain.policy.adapter.repository.IMappingSetRepository;
import vip.changpeng.myi18n.domain.policy.model.aggregate.MappingSetAggregate;
import vip.changpeng.myi18n.domain.policy.model.entity.MappingEntryEntity;
import vip.changpeng.myi18n.infrastructure.dao.IMappingEntryDao;
import vip.changpeng.myi18n.infrastructure.dao.IMappingSetDao;
import vip.changpeng.myi18n.infrastructure.dao.po.MappingEntryPO;
import vip.changpeng.myi18n.infrastructure.dao.po.MappingSetPO;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class MappingSetRepository implements IMappingSetRepository {

    @Resource
    private IMappingSetDao mappingSetDao;
    @Resource
    private IMappingEntryDao mappingEntryDao;

    @Override
    public List<MappingSetAggregate> listAll() {
        List<MappingSetPO> sets = mappingSetDao.selectAll();
        if (sets == null || sets.isEmpty()) {
            return List.of();
        }
        Map<String, List<MappingEntryPO>> grouped = new HashMap<>();
        for (MappingEntryPO entry : mappingEntryDao.selectAll()) {
            grouped.computeIfAbsent(entry.getSetId(), k -> new ArrayList<>()).add(entry);
        }
        List<MappingSetAggregate> list = new ArrayList<>(sets.size());
        for (MappingSetPO po : sets) {
            list.add(toAggregate(po, grouped.getOrDefault(po.getId(), List.of())));
        }
        return list;
    }

    @Override
    public Optional<MappingSetAggregate> findById(String id) {
        MappingSetPO po = mappingSetDao.selectById(id);
        if (po == null) {
            return Optional.empty();
        }
        return Optional.of(toAggregate(po, mappingEntryDao.selectBySetId(id)));
    }

    @Override
    public void save(MappingSetAggregate aggregate) {
        LocalDateTime now = LocalDateTime.now();
        mappingSetDao.upsert(MappingSetPO.builder()
                .id(aggregate.getId())
                .namespace(aggregate.getNamespace())
                .matchWholeValue(Boolean.TRUE.equals(aggregate.getMatchWholeValue()) ? 1 : 0)
                .enabled(Boolean.FALSE.equals(aggregate.getEnabled()) ? 0 : 1)
                .description(aggregate.getDescription() == null ? "" : aggregate.getDescription())
                .rowVersion(aggregate.getRowVersion() == null ? 0 : aggregate.getRowVersion())
                .updatedBy(aggregate.getUpdatedBy() == null ? "" : aggregate.getUpdatedBy())
                .createTime(now)
                .updateTime(now)
                .build());
        mappingEntryDao.deleteBySetId(aggregate.getId());
        if (aggregate.getEntries() != null && !aggregate.getEntries().isEmpty()) {
            List<MappingEntryPO> entries = new ArrayList<>(aggregate.getEntries().size());
            for (MappingEntryEntity e : aggregate.getEntries()) {
                entries.add(MappingEntryPO.builder()
                        .setId(aggregate.getId())
                        .sourceValue(e.getSourceValue())
                        .locale(e.getLocale())
                        .targetValue(e.getTargetValue())
                        .build());
            }
            mappingEntryDao.batchInsert(entries);
        }
    }

    @Override
    public void delete(String id) {
        mappingEntryDao.deleteBySetId(id);
        mappingSetDao.deleteById(id);
    }

    private MappingSetAggregate toAggregate(MappingSetPO po, List<MappingEntryPO> entryPOs) {
        List<MappingEntryEntity> entries = new ArrayList<>();
        if (entryPOs != null) {
            for (MappingEntryPO e : entryPOs) {
                entries.add(MappingEntryEntity.builder()
                        .id(e.getId())
                        .setId(e.getSetId())
                        .sourceValue(e.getSourceValue())
                        .locale(e.getLocale())
                        .targetValue(e.getTargetValue())
                        .build());
            }
        }
        return MappingSetAggregate.builder()
                .id(po.getId())
                .namespace(po.getNamespace())
                .matchWholeValue(po.getMatchWholeValue() != null && po.getMatchWholeValue() == 1)
                .enabled(po.getEnabled() == null || po.getEnabled() == 1)
                .description(po.getDescription() == null ? "" : po.getDescription())
                .rowVersion(po.getRowVersion() == null ? 0 : po.getRowVersion())
                .updatedBy(po.getUpdatedBy())
                .updateTime(po.getUpdateTime())
                .entries(entries)
                .build();
    }
}
