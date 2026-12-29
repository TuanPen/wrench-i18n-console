package vip.changpeng.myi18n.domain.collab.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** 术语库条目：源术语 + 目标语言译文 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GlossaryTermEntity {
    private Long id;
    private String namespace;
    private String sourceTerm;
    private String locale;
    private String targetTerm;
    private Boolean preferred;
    private String description;
    private String createdBy;
    private LocalDateTime createTime;
    private String updatedBy;
    private LocalDateTime updateTime;
}
