package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/** 语言返回 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocaleResponseDTO {

    private String localeTag;
    private String aliasCodes;
    private String fallback;
    private String direction;
    private Boolean enabled;
    private String displayName;
    /** 中文备注，说明这是什么语言 */
    private String remark;
    private Integer sort;
    private java.time.LocalDateTime createTime;
    private java.time.LocalDateTime updateTime;
}
