package vip.changpeng.myi18n.infrastructure.dao.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReleasePO {
    /** 单调递增版本号 */
    private Long version;
    /** 所属发布作用域 */
    private String scope;
    /** 状态：BUILDING / READY / FAILED */
    private String status;
    /** manifest 校验和（sha256） */
    private String manifestChecksum;
    /** 分片数 */
    private Integer shardCount;
    /** 词条数 */
    private Integer keyCount;
    /** 发布摘要 JSON */
    private String summaryJson;
    /** 发布人 */
    private String createdBy;
    /** 创建时间 */
    private LocalDateTime createTime;
    /** 发布备注 */
    private String note;
}
