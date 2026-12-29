package vip.changpeng.myi18n.infrastructure.dao.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** 缺失词条统计 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MissingKeyStatPO {

    /** 命名空间 */
    private String namespace;
    /** 词条完整 key */
    private String keyName;
    /** 请求语言 */
    private String locale;
    /** 累计缺失次数 */
    private Long missingCount;
    /** 首次出现时间 */
    private LocalDateTime firstSeen;
    /** 最近出现时间 */
    private LocalDateTime lastSeen;
}
