package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

/** 映射集保存请求 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MappingSetSaveRequestDTO {

    @NotBlank private String id;
    @NotBlank private String namespace;
    private Boolean matchWholeValue;
    private Boolean enabled;
    private String description;
    private List<MappingEntryDTO> entries;
}
