package vip.changpeng.myi18n.trigger.http.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import vip.changpeng.myi18n.types.common.Response;
import vip.changpeng.myi18n.types.enums.ResponseCode;
import vip.changpeng.myi18n.types.exception.AppException;

/**
 * 国际化接口统一异常处理，只作用于本组件控制器。
 */
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(basePackages = "vip.changpeng.myi18n.trigger")
public class I18nExceptionHandler {

    @ExceptionHandler(AppException.class)
    public Response<Void> handleAppException(AppException e) {
        return Response.fail(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Response<Void> handleValidation(MethodArgumentNotValidException e) {
        FieldError fieldError = e.getBindingResult().getFieldError();
        String detail = fieldError == null ? "invalid parameter"
                : fieldError.getField() + " " + fieldError.getDefaultMessage();
        return Response.fail(ResponseCode.ILLEGAL_PARAMETER.getCode(), detail);
    }

    @ExceptionHandler({MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class})
    public Response<Void> handleBadRequest(Exception e) {
        return Response.fail(ResponseCode.ILLEGAL_PARAMETER.getCode(), "请求参数缺失或格式错误");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Response<Void>> handleNoResource(NoResourceFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Response.fail(ResponseCode.NOT_FOUND));
    }

    @ExceptionHandler(Exception.class)
    public Response<Void> handleException(Exception e) {
        if (isAccessDenied(e)) {
            return Response.fail(ResponseCode.FORBIDDEN);
        }
        log.error("unexpected error", e);
        return Response.fail(ResponseCode.SYSTEM_ERROR);
    }

    private static boolean isAccessDenied(Throwable e) {
        Throwable current = e;
        while (current != null) {
            String name = current.getClass().getSimpleName();
            if ("AccessDeniedException".equals(name) || "AuthorizationDeniedException".equals(name)) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }
}
