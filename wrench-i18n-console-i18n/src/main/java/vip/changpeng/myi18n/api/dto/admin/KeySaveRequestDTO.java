package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

/** 词条保存请求（新建/更新） */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KeySaveRequestDTO {

    private Long id;
    @NotBlank private String namespace;
    @NotBlank private String module;
    @NotBlank private String name;
    private String keyType;
    private String description;
    private String context;
    private Integer maxLength;
    private List<TranslationDTO> translations;
}
