package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/** 词条导入结果 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KeyImportResultDTO {

    private int total;
    private int created;
    private int updated;
    private int skipped;
    private int failed;
    @Builder.Default
    private List<String> errors = new ArrayList<>();
}
