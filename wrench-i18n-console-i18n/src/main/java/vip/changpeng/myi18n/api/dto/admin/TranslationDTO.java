package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/** 译文入参 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TranslationDTO {

    private String locale;
    private String value;
    private String format;
    private String source;
}
