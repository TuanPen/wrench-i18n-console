package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 版本差异中的单条译文变化 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TranslationChangeDTO {

    private String fullKey;
    private String locale;
    private String before;
    private String after;
}
