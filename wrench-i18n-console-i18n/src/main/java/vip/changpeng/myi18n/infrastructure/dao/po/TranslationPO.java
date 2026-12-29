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
public class TranslationPO {
    /** 主键 */
    private Long id;
    /** 词条 id */
    private Long keyId;
    /** 语言标签 */
    private String locale;
    /** 渠道，空表示通用 */
    private String channel;
    /** 租户，空表示通用 */
    private String tenant;
    /** 译文模板 */
    private String value;
    /** 模板格式：PLAIN / ICU */
    private String format;
    /** 状态：DRAFT / REVIEWED */
    private String status;
    /** 来源：HUMAN / MT / IMPORT */
    private String source;
    /** 最后修改人 */
    private String updatedBy;
    /** 创建时间 */
    private LocalDateTime createTime;
    /** 更新时间 */
    private LocalDateTime updateTime;
}
