package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/** 规则动作 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RuleActionDTO {

    private String mode;
    private List<String> namespaces;
    private List<String> mappingSetIds;
    private List<FieldMappingDTO> fieldMappings;
    private List<FieldFormatDTO> fieldFormats;
    private String missingPolicy;
}
