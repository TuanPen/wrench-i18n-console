package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/** 发布版本返回 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReleaseResponseDTO {

    private Long version;
    private String status;
    private String manifestChecksum;
    private Integer shardCount;
    private Integer keyCount;
    private String summaryJson;
    private String createdBy;
    private java.time.LocalDateTime createTime;
    private String note;
}
