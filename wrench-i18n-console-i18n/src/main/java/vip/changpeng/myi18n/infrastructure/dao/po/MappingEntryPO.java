package vip.changpeng.myi18n.infrastructure.dao.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MappingEntryPO {
    /** 主键 */
    private Long id;
    /** 所属映射集 id */
    private String setId;
    /** 源值（精确匹配） */
    private String sourceValue;
    /** 语言标签 */
    private String locale;
    /** 目标译文 */
    private String targetValue;
}
