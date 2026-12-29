package vip.changpeng.myi18n.domain.catalog.model.aggregate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vip.changpeng.myi18n.domain.catalog.model.entity.TranslationEntity;
import vip.changpeng.myi18n.domain.catalog.model.valobj.KeyLifecycleEnumVO;
import vip.changpeng.myi18n.domain.catalog.model.valobj.KeyTypeEnumVO;
import vip.changpeng.myi18n.domain.catalog.model.valobj.TranslationStatusEnumVO;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 词条聚合：词条定义 + 各语言译文。译文状态 DRAFT/REVIEWED；词条废弃后仍可被旧引用读取。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KeyAggregate {

    private Long id;
    private String namespace;
    private String module;
    private String name;
    private String fullKey;
    private KeyTypeEnumVO keyType;
    private String description;
    private String context;
    private String placeholderSig;
    private Integer maxLength;
    private KeyLifecycleEnumVO lifecycle;
    private Integer rowVersion;
    private String createdBy;
    private LocalDateTime createTime;
    private String updatedBy;
    private LocalDateTime updateTime;

    @Builder.Default
    private List<TranslationEntity> translations = new ArrayList<>();

    public Optional<TranslationEntity> translationOf(String locale) {
        if (translations == null) {
            return Optional.empty();
        }
        return translations.stream().filter(t -> locale.equals(t.getLocale())).findFirst();
    }

    public void deprecate() {
        this.lifecycle = KeyLifecycleEnumVO.DEPRECATED;
    }

    public boolean isDeprecated() {
        return lifecycle == KeyLifecycleEnumVO.DEPRECATED;
    }

    public long countReviewed() {
        if (translations == null) {
            return 0;
        }
        return translations.stream().filter(t -> t.getStatus() == TranslationStatusEnumVO.REVIEWED).count();
    }
}
