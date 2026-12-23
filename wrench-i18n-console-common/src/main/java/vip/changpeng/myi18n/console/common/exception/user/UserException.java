package vip.changpeng.myi18n.console.common.exception.user;

import vip.changpeng.myi18n.console.common.exception.base.BaseException;

/**
 * 用户信息异常类
 * 
 * @author wrench
 */
public class UserException extends BaseException
{
    private static final long serialVersionUID = 1L;

    public UserException(String code, Object[] args)
    {
        super("user", code, args, null);
    }
}
