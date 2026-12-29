package vip.changpeng.myi18n.domain.catalog.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 词条保存前校验链的输入。translations 为合并后的全量译文。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KeyValidateCommandEntity {

    private Long id;
    private String namespace;
    private String module;
    private String name;
    private String keyType;
    private String description;
    private String context;
    private Integer maxLength;
    private List<TranslationEntity> translations;
    private String operator;
}
