package vip.changpeng.myi18n.infrastructure.adapter.repository.control;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Repository;
import vip.changpeng.myi18n.domain.catalog.adapter.repository.ILocaleRegistryRepository;
import vip.changpeng.myi18n.domain.catalog.model.aggregate.LocaleRegistryAggregate;
import vip.changpeng.myi18n.domain.catalog.model.entity.LocaleEntity;
import vip.changpeng.myi18n.domain.catalog.model.valobj.DirectionEnumVO;
import vip.changpeng.myi18n.infrastructure.dao.ILocaleDao;
import vip.changpeng.myi18n.infrastructure.dao.po.LocalePO;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Repository
public class LocaleRegistryRepository implements ILocaleRegistryRepository {

    @Resource
    private ILocaleDao localeDao;

    @Override
    public LocaleRegistryAggregate load() {
        List<LocaleEntity> list = new ArrayList<>();
        for (LocalePO po : localeDao.selectAll()) {
            list.add(toEntity(po));
        }
        return LocaleRegistryAggregate.builder().locales(list).build();
    }

    @Override
    public void save(LocaleRegistryAggregate aggregate) {
        if (aggregate == null || aggregate.getLocales() == null) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        for (LocaleEntity entity : aggregate.getLocales()) {
            localeDao.upsert(LocalePO.builder()
                    .localeTag(entity.getLocaleTag())
                    .aliasCodes(entity.getAliasCodes() == null ? "" : entity.getAliasCodes())
                    .fallback(entity.getFallback())
                    .direction(entity.getDirection() == null ? DirectionEnumVO.LTR.code() : entity.getDirection().code())
                    .enabled(Boolean.FALSE.equals(entity.getEnabled()) ? 0 : 1)
                    .displayName(entity.getDisplayName() == null ? "" : entity.getDisplayName())
                    .remark(entity.getRemark() == null ? "" : entity.getRemark())
                    .sort(entity.getSort() == null ? 0 : entity.getSort())
                    .createTime(entity.getCreateTime() == null ? now : entity.getCreateTime())
                    .updateTime(entity.getUpdateTime() == null ? now : entity.getUpdateTime())
                    .build());
        }
    }

    private LocaleEntity toEntity(LocalePO po) {
        return LocaleEntity.builder()
                .localeTag(po.getLocaleTag())
                .aliasCodes(po.getAliasCodes() == null ? "" : po.getAliasCodes())
                .fallback(po.getFallback() == null || po.getFallback().isBlank() ? null : po.getFallback())
                .direction(DirectionEnumVO.fromCode(po.getDirection()))
                .enabled(po.getEnabled() != null && po.getEnabled() == 1)
                .displayName(po.getDisplayName() == null ? "" : po.getDisplayName())
                .remark(po.getRemark() == null ? "" : po.getRemark())
                .sort(po.getSort() == null ? 0 : po.getSort())
                .createTime(po.getCreateTime())
                .updateTime(po.getUpdateTime())
                .build();
    }
}
