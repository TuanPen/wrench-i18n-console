package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

/** 单条译文保存请求 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TranslationUpsertRequestDTO {

    @NotBlank private String value;
    private String format;
    private String source;
}
