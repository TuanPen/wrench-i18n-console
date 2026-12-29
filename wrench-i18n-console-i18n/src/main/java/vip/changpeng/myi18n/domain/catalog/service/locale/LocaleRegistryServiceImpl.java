package vip.changpeng.myi18n.domain.catalog.service.locale;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.changpeng.myi18n.domain.catalog.adapter.repository.ILocaleRegistryRepository;
import vip.changpeng.myi18n.domain.catalog.model.aggregate.LocaleRegistryAggregate;
import vip.changpeng.myi18n.domain.catalog.model.entity.LocaleEntity;
import vip.changpeng.myi18n.domain.catalog.model.valobj.DirectionEnumVO;
import vip.changpeng.myi18n.domain.catalog.service.ILocaleRegistryService;
import vip.changpeng.myi18n.domain.shared.model.valobj.LocaleTagVO;
import vip.changpeng.myi18n.types.enums.ResponseCode;
import vip.changpeng.myi18n.types.exception.AppException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class LocaleRegistryServiceImpl implements ILocaleRegistryService {

    @Resource
    private ILocaleRegistryRepository localeRegistryRepository;

    @Override
    public List<LocaleEntity> list() {
        return loadRegistry().getLocales();
    }

    @Override
    public LocaleRegistryAggregate loadRegistry() {
        LocaleRegistryAggregate aggregate = localeRegistryRepository.load();
        return aggregate == null ? LocaleRegistryAggregate.builder().locales(new ArrayList<>()).build() : aggregate;
    }

    @Override
    public LocaleEntity save(LocaleEntity entity, String operator) {
        if (entity == null || entity.getLocaleTag() == null || entity.getLocaleTag().isBlank()) {
            throw new AppException(ResponseCode.INVALID_LOCALE_TAG, "localeTag is required");
        }
        String tag = LocaleTagVO.parse(entity.getLocaleTag()).getTag();
        LocalDateTime now = LocalDateTime.now();
        LocaleEntity toSave = LocaleEntity.builder()
                .localeTag(tag)
                .aliasCodes(normalizeAliases(entity.getAliasCodes()))
                .fallback(entity.getFallback() == null || entity.getFallback().isBlank() ? null
                        : LocaleTagVO.parse(entity.getFallback()).getTag())
                .direction(entity.getDirection() == null ? DirectionEnumVO.LTR : entity.getDirection())
                .enabled(entity.getEnabled() == null || entity.getEnabled())
                .displayName(entity.getDisplayName() == null || entity.getDisplayName().isBlank()
                        ? tag : entity.getDisplayName().trim())
                .remark(normalizeRemark(entity.getRemark()))
                .sort(entity.getSort() == null ? 0 : entity.getSort())
                .updateTime(now)
                .build();

        LocaleRegistryAggregate current = loadRegistry();
        List<LocaleEntity> locales = new ArrayList<>(current.getLocales());
        int index = -1;
        for (int i = 0; i < locales.size(); i++) {
            if (tag.equals(locales.get(i).getLocaleTag())) {
                index = i;
                break;
            }
        }
        if (index >= 0) {
            toSave.setCreateTime(locales.get(index).getCreateTime());
            locales.set(index, toSave);
        } else {
            toSave.setCreateTime(now);
            locales.add(toSave);
        }
        LocaleRegistryAggregate next = LocaleRegistryAggregate.builder().locales(locales).build();
        next.assertValid();
        localeRegistryRepository.save(next);
        return next.find(tag).orElse(toSave);
    }

    private static String normalizeRemark(String remark) {
        if (remark == null || remark.isBlank()) {
            return "";
        }
        String trimmed = remark.trim();
        if (trimmed.length() > 255) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "remark too long (max 255)");
        }
        return trimmed;
    }

    private static String normalizeAliases(String aliasCodes) {
        String joined = String.join(",", LocaleRegistryAggregate.splitAliases(aliasCodes));
        return joined;
    }
}
