package vip.changpeng.myi18n.infrastructure.dao.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** 转换模拟样例 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SimulateSamplePO {

    /** 主键 */
    private Long id;
    /** 样例名称 */
    private String name;
    /** 模拟路由 */
    private String route;
    /** 响应内容类型 */
    private String contentType;
    /** 显式语言 */
    private String locale;
    /** Accept-Language */
    private String acceptLanguage;
    /** 用户偏好语言 */
    private String userLocale;
    /** Cookie 语言 */
    private String cookieLocale;
    /** 路由默认语言 */
    private String routeDefaultLocale;
    /** 是否跳过转换 */
    private Integer optOut;
    /** 示例响应体 */
    private String body;
    /** 创建人 */
    private String createdBy;
    /** 创建时间 */
    private LocalDateTime createTime;
}
