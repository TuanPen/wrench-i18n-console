package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/** 机翻结果 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MachineTranslateResultDTO {
    private String sourceLocale;
    private String targetLocale;
    @Builder.Default
    private List<String> translations = new ArrayList<>();
    private boolean reviewRequired;
    private String note;
}
