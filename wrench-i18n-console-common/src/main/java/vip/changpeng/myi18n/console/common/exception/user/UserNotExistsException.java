package vip.changpeng.myi18n.console.common.exception.user;

/**
 * 用户不存在异常类
 * 
 * @author wrench
 */
public class UserNotExistsException extends UserException
{
    private static final long serialVersionUID = 1L;

    public UserNotExistsException()
    {
        super("user.not.exists", null);
    }
}
