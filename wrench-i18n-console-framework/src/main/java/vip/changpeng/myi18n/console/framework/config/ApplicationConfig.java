package vip.changpeng.myi18n.console.framework.config;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.TimeZone;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalTimeSerializer;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * 程序注解配置
 *
 * @author wrench
 */
@Configuration
// 表示通过aop框架暴露该代理对象,AopContext能够访问
@EnableAspectJAutoProxy(exposeProxy = true)
// 指定要扫描的Mapper类的包的路径
@MapperScan("vip.changpeng.myi18n.console.**.mapper")
public class ApplicationConfig
{
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    /**
     * 时区与时间格式配置：LocalDateTime 统一输出 yyyy-MM-dd HH:mm:ss（北京时间），前端直接展示
     */
    @Bean
    public Jackson2ObjectMapperBuilderCustomizer jacksonObjectMapperCustomization()
    {
        return jacksonObjectMapperBuilder -> jacksonObjectMapperBuilder
                .timeZone(TimeZone.getDefault())
                .simpleDateFormat("yyyy-MM-dd HH:mm:ss")
                .serializers(new LocalDateTimeSerializer(DATE_TIME_FORMATTER),
                        new LocalDateSerializer(DATE_FORMATTER),
                        new LocalTimeSerializer(TIME_FORMATTER))
                .deserializerByType(LocalDateTime.class, new FlexibleLocalDateTimeDeserializer());
    }

    /**
     * LocalDateTime 反序列化：兼容 ISO（yyyy-MM-ddTHH:mm:ss）、空格格式（yyyy-MM-dd HH:mm:ss）与纯日期
     */
    private static class FlexibleLocalDateTimeDeserializer extends JsonDeserializer<LocalDateTime>
    {
        @Override
        public Class<?> handledType()
        {
            return LocalDateTime.class;
        }

        @Override
        public LocalDateTime deserialize(JsonParser parser, DeserializationContext context) throws IOException
        {
            String text = parser.getValueAsString();
            if (text == null || text.isBlank())
            {
                return null;
            }
            String value = text.trim();
            try
            {
                return LocalDateTime.parse(value, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            }
            catch (DateTimeParseException ignored)
            {
                // 继续尝试其它格式
            }
            try
            {
                return LocalDateTime.parse(value, DATE_TIME_FORMATTER);
            }
            catch (DateTimeParseException ignored)
            {
                // 继续尝试纯日期
            }
            try
            {
                return LocalDate.parse(value, DATE_FORMATTER).atStartOfDay();
            }
            catch (DateTimeParseException e)
            {
                throw context.weirdStringException(value, LocalDateTime.class,
                        "支持的格式：yyyy-MM-dd HH:mm:ss 或 yyyy-MM-ddTHH:mm:ss");
            }
        }
    }
}
