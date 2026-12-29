package vip.changpeng.myi18n.infrastructure.adapter.repository.control;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Repository;
import vip.changpeng.myi18n.domain.catalog.adapter.repository.IKeyRepository;
import vip.changpeng.myi18n.domain.catalog.model.aggregate.KeyAggregate;
import vip.changpeng.myi18n.domain.catalog.model.entity.TranslationEntity;
import vip.changpeng.myi18n.domain.catalog.model.valobj.KeyLifecycleEnumVO;
import vip.changpeng.myi18n.domain.catalog.model.valobj.KeyTypeEnumVO;
import vip.changpeng.myi18n.domain.catalog.model.valobj.TranslationFormatEnumVO;
import vip.changpeng.myi18n.domain.catalog.model.valobj.TranslationSourceEnumVO;
import vip.changpeng.myi18n.domain.catalog.model.valobj.TranslationStatusEnumVO;
import vip.changpeng.myi18n.infrastructure.dao.IKeyDao;
import vip.changpeng.myi18n.infrastructure.dao.ITranslationDao;
import vip.changpeng.myi18n.infrastructure.dao.po.KeyPO;
import vip.changpeng.myi18n.infrastructure.dao.po.TranslationPO;
import vip.changpeng.myi18n.types.enums.ResponseCode;
import vip.changpeng.myi18n.types.exception.AppException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class KeyRepository implements IKeyRepository {

    @Resource
    private IKeyDao keyDao;
    @Resource
    private ITranslationDao translationDao;

    @Override
    public Optional<KeyAggregate> findById(Long id) {
        KeyPO po = keyDao.selectById(id);
        if (po == null) {
            return Optional.empty();
        }
        return Optional.of(toAggregate(po, translationDao.selectByKeyId(id)));
    }

    @Override
    public Optional<KeyAggregate> findByFullKey(String fullKey) {
        KeyPO po = keyDao.selectByFullKey(fullKey);
        if (po == null) {
            return Optional.empty();
        }
        return Optional.of(toAggregate(po, translationDao.selectByKeyId(po.getId())));
    }

    @Override
    public boolean existsByFullKey(String fullKey) {
        return keyDao.countByFullKey(fullKey) > 0;
    }

    @Override
    public List<KeyAggregate> listByNamespace(String namespace) {
        List<KeyAggregate> list = new ArrayList<>();
        for (KeyPO po : keyDao.selectByNamespace(namespace)) {
            list.add(toAggregate(po, translationDao.selectByKeyId(po.getId())));
        }
        return list;
    }

    @Override
    public List<KeyAggregate> listForSnapshot() {
        List<KeyPO> keys = keyDao.selectAll();
        Map<Long, List<TranslationPO>> grouped = new HashMap<>();
        for (TranslationPO t : translationDao.selectAll()) {
            grouped.computeIfAbsent(t.getKeyId(), k -> new ArrayList<>()).add(t);
        }
        List<KeyAggregate> list = new ArrayList<>(keys.size());
        for (KeyPO po : keys) {
            list.add(toAggregate(po, grouped.getOrDefault(po.getId(), List.of())));
        }
        return list;
    }

    @Override
    public Long save(KeyAggregate aggregate) {
        LocalDateTime now = LocalDateTime.now();
        KeyPO po = toPO(aggregate);
        po.setCreateTime(aggregate.getCreateTime() == null ? now : aggregate.getCreateTime());
        po.setUpdateTime(aggregate.getUpdateTime() == null ? now : aggregate.getUpdateTime());
        if (aggregate.getId() == null) {
            po.setRowVersion(0);
            keyDao.insert(po);
            aggregate.setId(po.getId());
            aggregate.setRowVersion(0);
        } else {
            int updated = keyDao.update(po);
            if (updated == 0) {
                throw new AppException(ResponseCode.CONFLICT, "key was changed concurrently: " + aggregate.getFullKey());
            }
            aggregate.setRowVersion(aggregate.getRowVersion() == null ? 1 : aggregate.getRowVersion() + 1);
        }
        if (aggregate.getTranslations() != null) {
            for (TranslationEntity t : aggregate.getTranslations()) {
                t.setKeyId(aggregate.getId());
                translationDao.upsert(toPO(t, now));
            }
        }
        return aggregate.getId();
    }

    private KeyAggregate toAggregate(KeyPO po, List<TranslationPO> translations) {
        List<TranslationEntity> list = new ArrayList<>();
        if (translations != null) {
            for (TranslationPO t : translations) {
                list.add(toEntity(t));
            }
        }
        return KeyAggregate.builder()
                .id(po.getId())
                .namespace(po.getNamespace())
                .module(po.getModule())
                .name(po.getName())
                .fullKey(po.getFullKey())
                .keyType(KeyTypeEnumVO.valueOf(po.getKeyType()))
                .description(po.getDescription() == null ? "" : po.getDescription())
                .context(po.getContext() == null ? "" : po.getContext())
                .placeholderSig(po.getPlaceholderSig() == null ? "" : po.getPlaceholderSig())
                .maxLength(po.getMaxLength() == null ? 0 : po.getMaxLength())
                .lifecycle(KeyLifecycleEnumVO.valueOf(po.getLifecycle()))
                .rowVersion(po.getRowVersion() == null ? 0 : po.getRowVersion())
                .createdBy(po.getCreatedBy())
                .createTime(po.getCreateTime())
                .updatedBy(po.getUpdatedBy())
                .updateTime(po.getUpdateTime())
                .translations(list)
                .build();
    }

    private KeyPO toPO(KeyAggregate aggregate) {
        return KeyPO.builder()
                .id(aggregate.getId())
                .namespace(aggregate.getNamespace())
                .module(aggregate.getModule())
                .name(aggregate.getName())
                .fullKey(aggregate.getFullKey())
                .keyType(aggregate.getKeyType() == null ? KeyTypeEnumVO.UI.name() : aggregate.getKeyType().name())
                .description(aggregate.getDescription() == null ? "" : aggregate.getDescription())
                .context(aggregate.getContext() == null ? "" : aggregate.getContext())
                .placeholderSig(aggregate.getPlaceholderSig() == null ? "" : aggregate.getPlaceholderSig())
                .maxLength(aggregate.getMaxLength() == null ? 0 : aggregate.getMaxLength())
                .lifecycle(aggregate.getLifecycle() == null ? KeyLifecycleEnumVO.ACTIVE.name() : aggregate.getLifecycle().name())
                .rowVersion(aggregate.getRowVersion() == null ? 0 : aggregate.getRowVersion())
                .createdBy(aggregate.getCreatedBy() == null ? "" : aggregate.getCreatedBy())
                .createTime(aggregate.getCreateTime())
                .updatedBy(aggregate.getUpdatedBy() == null ? "" : aggregate.getUpdatedBy())
                .updateTime(aggregate.getUpdateTime())
                .build();
    }

    private TranslationEntity toEntity(TranslationPO po) {
        return TranslationEntity.builder()
                .id(po.getId())
                .keyId(po.getKeyId())
                .locale(po.getLocale())
                .channel(po.getChannel() == null ? "" : po.getChannel())
                .tenant(po.getTenant() == null ? "" : po.getTenant())
                .value(po.getValue())
                .format(TranslationFormatEnumVO.valueOf(po.getFormat()))
                .status(TranslationStatusEnumVO.valueOf(po.getStatus()))
                .source(TranslationSourceEnumVO.valueOf(po.getSource()))
                .updatedBy(po.getUpdatedBy())
                .updateTime(po.getUpdateTime())
                .build();
    }

    private TranslationPO toPO(TranslationEntity t, LocalDateTime now) {
        return TranslationPO.builder()
                .id(t.getId())
                .keyId(t.getKeyId())
                .locale(t.getLocale())
                .channel(t.getChannel() == null ? "" : t.getChannel())
                .tenant(t.getTenant() == null ? "" : t.getTenant())
                .value(t.getValue())
                .format(t.getFormat() == null ? TranslationFormatEnumVO.PLAIN.name() : t.getFormat().name())
                .status(t.getStatus() == null ? TranslationStatusEnumVO.DRAFT.name() : t.getStatus().name())
                .source(t.getSource() == null ? TranslationSourceEnumVO.HUMAN.name() : t.getSource().name())
                .updatedBy(t.getUpdatedBy() == null ? "" : t.getUpdatedBy())
                .createTime(now)
                .updateTime(t.getUpdateTime() == null ? now : t.getUpdateTime())
                .build();
    }
}
