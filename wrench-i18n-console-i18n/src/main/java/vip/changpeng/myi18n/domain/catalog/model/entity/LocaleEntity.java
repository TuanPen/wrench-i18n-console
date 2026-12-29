package vip.changpeng.myi18n.domain.catalog.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vip.changpeng.myi18n.domain.catalog.model.valobj.DirectionEnumVO;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocaleEntity {

    private String localeTag;
    /** 逗号分隔的历史别名，如 CN,zh-Hans-CN */
    private String aliasCodes;
    /** 显式回退父级，可为空 */
    private String fallback;
    private DirectionEnumVO direction;
    private Boolean enabled;
    private String displayName;
    /** 中文备注，说明这是什么语言 */
    private String remark;
    private Integer sort;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
