package vip.changpeng.myi18n.console.common.enums;

/**
 * 限流类型
 *
 * @author wrench
 */

public enum LimitType
{
    /**
     * 默认策略全局限流
     */
    DEFAULT,

    /**
     * 根据请求者IP进行限流
     */
    IP
}
