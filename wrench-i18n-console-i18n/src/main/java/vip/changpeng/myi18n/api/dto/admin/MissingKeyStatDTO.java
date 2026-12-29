package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** 缺失词条统计项 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MissingKeyStatDTO {

    private String namespace;
    private String key;
    private String locale;
    private long missingCount;
    private LocalDateTime firstSeen;
    private LocalDateTime lastSeen;
}
