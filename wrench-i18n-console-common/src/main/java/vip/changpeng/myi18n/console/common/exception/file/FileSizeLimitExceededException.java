package vip.changpeng.myi18n.console.common.exception.file;

/**
 * 文件名大小限制异常类
 * 
 * @author wrench
 */
public class FileSizeLimitExceededException extends FileException
{
    private static final long serialVersionUID = 1L;

    public FileSizeLimitExceededException(long defaultMaxSize)
    {
        super("upload.exceed.maxSize", new Object[] { defaultMaxSize });
    }
}
