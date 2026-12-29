package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/** 机翻请求（结果仅供译员参考，需人工审校后保存） */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MachineTranslateRequestDTO {
    private String sourceLocale;
    private String targetLocale;
    private String namespace;
    @Builder.Default
    private List<String> texts = new ArrayList<>();
}
