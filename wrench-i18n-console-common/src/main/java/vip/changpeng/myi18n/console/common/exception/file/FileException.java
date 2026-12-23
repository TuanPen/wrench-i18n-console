package vip.changpeng.myi18n.console.common.exception.file;

import vip.changpeng.myi18n.console.common.exception.base.BaseException;

/**
 * 文件信息异常类
 * 
 * @author wrench
 */
public class FileException extends BaseException
{
    private static final long serialVersionUID = 1L;

    public FileException(String code, Object[] args)
    {
        super("file", code, args, null);
    }

}
