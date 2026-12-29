package vip.changpeng.myi18n.domain.catalog.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vip.changpeng.myi18n.domain.catalog.model.valobj.TranslationFormatEnumVO;
import vip.changpeng.myi18n.domain.catalog.model.valobj.TranslationSourceEnumVO;
import vip.changpeng.myi18n.domain.catalog.model.valobj.TranslationStatusEnumVO;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TranslationEntity {

    private Long id;
    private Long keyId;
    private String locale;
    private String channel;
    private String tenant;
    private String value;
    private TranslationFormatEnumVO format;
    private TranslationStatusEnumVO status;
    private TranslationSourceEnumVO source;
    private String updatedBy;
    private LocalDateTime updateTime;

    public String scopeKey() {
        return locale + "|" + (channel == null ? "" : channel) + "|" + (tenant == null ? "" : tenant);
    }
}
