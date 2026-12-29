package vip.changpeng.myi18n.domain.release.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 快照构建结果：manifest 校验和、分片数/明细、key 数。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SnapshotBuildResultVO {

    private String manifestChecksum;
    private Integer shardCount;
    private Integer keyCount;
    private String summaryJson;
    private List<ShardRefVO> shards;
}
