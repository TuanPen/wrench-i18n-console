package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

/** 语言保存请求 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocaleSaveRequestDTO {

    @NotBlank private String localeTag;
    private String aliasCodes;
    private String fallback;
    private String direction;
    private Boolean enabled;
    private String displayName;
    /** 中文备注，说明这是什么语言 */
    private String remark;
    private Integer sort;
}
