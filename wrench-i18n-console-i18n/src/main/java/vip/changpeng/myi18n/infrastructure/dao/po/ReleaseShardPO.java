package vip.changpeng.myi18n.infrastructure.dao.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReleaseShardPO {
    /** 主键 */
    private Long id;
    /** 所属发布版本 */
    private Long version;
    /** 命名空间 */
    private String namespace;
    /** 语言标签 */
    private String locale;
    /** 分桶编号 */
    private Integer bucket;
    /** 产物 sha256（64 位十六进制） */
    private String sha256;
    /** 分片词条数 */
    private Integer keyCount;
    /** 分片压缩后字节数 */
    private Long sizeBytes;
    /** 分片编码（固定 gzip，未落库） */
    private String encoding;
}
