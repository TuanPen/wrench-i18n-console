package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

/** 命名空间保存请求 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NamespaceSaveRequestDTO {

    @NotBlank private String namespace;
    private String appChannel;
    private String missingPolicy;
    private Boolean enabled;
    private Boolean embeddedMarkerEnabled;
    private String description;
}
