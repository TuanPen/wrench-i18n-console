package vip.changpeng.myi18n.infrastructure.dao.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KeyPO {
    /** 主键 */
    private Long id;
    /** 所属命名空间 */
    private String namespace;
    /** 模块名，分桶依据 */
    private String module;
    /** 词条名 */
    private String name;
    /** 完整 key：namespace.module.name */
    private String fullKey;
    /** 词条类型：UI / ERROR / CONTENT_META */
    private String keyType;
    /** 说明 */
    private String description;
    /** 使用场景说明，供译者参考 */
    private String context;
    /** 参数签名，如 n:NUMBER,g:SELECT */
    private String placeholderSig;
    /** 译文最大长度，0 不限制 */
    private Integer maxLength;
    /** 生命周期：ACTIVE / DEPRECATED */
    private String lifecycle;
    /** 乐观锁版本号 */
    private Integer rowVersion;
    /** 创建人 */
    private String createdBy;
    /** 创建时间 */
    private LocalDateTime createTime;
    /** 最后修改人 */
    private String updatedBy;
    /** 更新时间 */
    private LocalDateTime updateTime;
}
