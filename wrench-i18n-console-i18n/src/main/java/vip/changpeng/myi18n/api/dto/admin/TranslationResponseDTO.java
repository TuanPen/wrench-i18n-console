package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/** 译文返回 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TranslationResponseDTO {

    private String locale;
    private String value;
    private String format;
    private String status;
    private String source;
    private String updatedBy;
    private java.time.LocalDateTime updateTime;
}
