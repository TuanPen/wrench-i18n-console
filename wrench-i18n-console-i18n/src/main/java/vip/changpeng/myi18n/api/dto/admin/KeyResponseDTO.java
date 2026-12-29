package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/** 词条返回 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KeyResponseDTO {

    private Long id;
    private String namespace;
    private String module;
    private String name;
    private String fullKey;
    private String keyType;
    private String description;
    private String context;
    private String placeholderSig;
    private Integer maxLength;
    private String lifecycle;
    private Integer rowVersion;
    private String createdBy;
    private java.time.LocalDateTime createTime;
    private String updatedBy;
    private java.time.LocalDateTime updateTime;
    private List<TranslationResponseDTO> translations;
}
