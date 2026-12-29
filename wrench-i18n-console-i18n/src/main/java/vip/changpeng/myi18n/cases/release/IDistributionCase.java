package vip.changpeng.myi18n.cases.release;

import vip.changpeng.myi18n.api.dto.inner.DistributionPointerDTO;

/**
 * 快照分发用例：给数据面提供 pointer / manifest / blob，并做内部令牌校验。
 */
public interface IDistributionCase {

    boolean tokenValid(String token);

    DistributionPointerDTO pointer(String scope);

    /** 不存在返回 null */
    byte[] manifest(long version);

    /** 不存在返回 null */
    byte[] blob(String sha256);
}
