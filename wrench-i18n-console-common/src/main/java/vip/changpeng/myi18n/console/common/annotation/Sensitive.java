package vip.changpeng.myi18n.console.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import vip.changpeng.myi18n.console.common.config.serializer.SensitiveJsonSerializer;
import vip.changpeng.myi18n.console.common.enums.DesensitizedType;

/**
 * 数据脱敏注解
 *
 * @author wrench
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@JacksonAnnotationsInside
@JsonSerialize(using = SensitiveJsonSerializer.class)
public @interface Sensitive
{
    DesensitizedType desensitizedType();
}
