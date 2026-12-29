package vip.changpeng.myi18n.domain.catalog.model.aggregate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vip.changpeng.myi18n.domain.catalog.model.valobj.MissingPolicyEnumVO;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NamespaceAggregate {

    private String namespace;
    private String appChannel;
    private MissingPolicyEnumVO missingPolicy;
    private Boolean embeddedMarkerEnabled;
    private String description;
    private Boolean enabled;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
