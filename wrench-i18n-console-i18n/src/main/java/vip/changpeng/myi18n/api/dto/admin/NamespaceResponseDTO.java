package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/** 命名空间返回 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NamespaceResponseDTO {

    private String namespace;
    private String appChannel;
    private String missingPolicy;
    private Boolean enabled;
    private Boolean embeddedMarkerEnabled;
    private String description;
    private java.time.LocalDateTime createTime;
    private java.time.LocalDateTime updateTime;
}
