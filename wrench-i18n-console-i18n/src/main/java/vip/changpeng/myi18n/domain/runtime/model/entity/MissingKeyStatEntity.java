package vip.changpeng.myi18n.domain.runtime.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** 线上缺失词条累计统计（namespace + key + locale 唯一） */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MissingKeyStatEntity {

    private String namespace;
    private String key;
    private String locale;
    private long missingCount;
    private LocalDateTime firstSeen;
    private LocalDateTime lastSeen;
}
