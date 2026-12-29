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
public class LocalePO {
    /** BCP 47 规范标签，如 zh-CN / en-US */
    private String localeTag;
    /** 逗号分隔别名，如 CN,zh-Hans-CN */
    private String aliasCodes;
    /** 显式回退父级；空表示走通用裁剪回退 */
    private String fallback;
    /** 文字方向：ltr / rtl */
    private String direction;
    /** 是否启用：1=启用，0=停用 */
    private Integer enabled;
    /** 语言显示名 */
    private String displayName;
    /** 中文备注，说明这是什么语言 */
    private String remark;
    /** 排序号，越小越靠前 */
    private Integer sort;
    /** 创建时间 */
    private LocalDateTime createTime;
    /** 更新时间 */
    private LocalDateTime updateTime;
}
