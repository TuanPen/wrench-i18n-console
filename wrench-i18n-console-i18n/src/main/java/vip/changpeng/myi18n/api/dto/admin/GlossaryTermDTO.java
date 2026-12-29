package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 术语库条目 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GlossaryTermDTO {
    private Long id;
    private String namespace;
    private String sourceTerm;
    private String locale;
    private String targetTerm;
    private Boolean preferred;
    private String description;
    private String createdBy;
    private String updatedBy;
    private java.time.LocalDateTime updateTime;
}
