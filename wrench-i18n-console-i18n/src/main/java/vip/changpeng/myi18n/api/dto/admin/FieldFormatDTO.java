package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/** 字段格式 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FieldFormatDTO {

    private String selector;
    private String formatKey;
    private String timezone;
}
