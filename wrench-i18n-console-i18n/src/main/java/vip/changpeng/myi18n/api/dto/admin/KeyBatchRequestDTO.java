package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/** 批量操作请求：审校/废弃/复制译文共用 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KeyBatchRequestDTO {

    private List<Long> ids;
    private String locale;
    private String fromLocale;
    private String toLocale;
}
