package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/** 映射条目 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MappingEntryDTO {

    private String sourceValue;
    private String locale;
    private String targetValue;
}
