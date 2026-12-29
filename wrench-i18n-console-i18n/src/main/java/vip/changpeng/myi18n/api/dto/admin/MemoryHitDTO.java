package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 翻译记忆命中 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemoryHitDTO {
    private String fullKey;
    private String namespace;
    private String sourceLocale;
    private String targetLocale;
    private String sourceText;
    private String targetText;
    private int score;
}
