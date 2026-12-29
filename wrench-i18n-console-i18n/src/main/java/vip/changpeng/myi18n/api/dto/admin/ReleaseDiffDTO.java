package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/** 两个发布版本之间的内容差异 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReleaseDiffDTO {

    private long fromVersion;
    private long toVersion;
    /** true 表示 to 为当前草稿内容 */
    private boolean draft;
    @Builder.Default
    private List<String> addedKeys = new ArrayList<>();
    @Builder.Default
    private List<String> removedKeys = new ArrayList<>();
    @Builder.Default
    private List<TranslationChangeDTO> translationChanges = new ArrayList<>();
    private boolean rulesChanged;
    @Builder.Default
    private List<String> addedMappingSets = new ArrayList<>();
    @Builder.Default
    private List<String> removedMappingSets = new ArrayList<>();
    @Builder.Default
    private List<String> changedMappingSets = new ArrayList<>();
}
