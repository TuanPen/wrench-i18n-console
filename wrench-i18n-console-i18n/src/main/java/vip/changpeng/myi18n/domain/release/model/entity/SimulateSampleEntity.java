package vip.changpeng.myi18n.domain.release.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** 转换模拟调试样例 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SimulateSampleEntity {

    private Long id;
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
