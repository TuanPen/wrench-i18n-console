package vip.changpeng.myi18n.api.dto.admin;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** 调试样例（保存/加载转换模拟输入） */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SimulateSampleDTO {

    private Long id;
    @NotBlank
    private String name;
    private String route;
    private String contentType;
    private String locale;
    private String acceptLanguage;
    private String userLocale;
    private String cookieLocale;
    private String routeDefaultLocale;
    private Boolean optOut;
    private String body;
    private String createdBy;
    private LocalDateTime createTime;
}
