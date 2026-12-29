package vip.changpeng.myi18n.infrastructure.dao.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** 术语库表 PO */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GlossaryTermPO {
    private Long id;
    private String namespace;
    private String sourceTerm;
    private String locale;
    private String targetTerm;
    private Integer preferred;
    private String description;
    private String createdBy;
    private LocalDateTime createTime;
    private String updatedBy;
    private LocalDateTime updateTime;
}
