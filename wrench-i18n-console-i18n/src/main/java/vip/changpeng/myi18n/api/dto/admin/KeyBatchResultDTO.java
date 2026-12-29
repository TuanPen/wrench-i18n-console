package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/** 批量操作结果 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KeyBatchResultDTO {

    private int total;
    private int success;
    private int failed;
    @Builder.Default
    private List<String> errors = new ArrayList<>();
}
