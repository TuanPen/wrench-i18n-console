package vip.changpeng.myi18n.domain.release.model.aggregate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vip.changpeng.myi18n.domain.release.model.valobj.ReleaseStatusEnumVO;

import java.time.LocalDateTime;

/**
 * 发布版本：READY 后内容不可变，只由指针决定是否生效。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReleaseAggregate {

    private Long version;
    private String scope;
    private ReleaseStatusEnumVO status;
    private String manifestChecksum;
    private Integer shardCount;
    private Integer keyCount;
    private String summaryJson;
    private String createdBy;
    private LocalDateTime createTime;
    private String note;

    public boolean isReady() {
        return status == ReleaseStatusEnumVO.READY;
    }
}
