package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/** 映射集返回 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MappingSetResponseDTO {

    private String id;
    private String namespace;
    private Boolean matchWholeValue;
    private Boolean enabled;
    private String description;
    private String updatedBy;
    private java.time.LocalDateTime updateTime;
    private List<MappingEntryDTO> entries;
}
