package vip.changpeng.myi18n.domain.catalog.service.key.filter;

import org.springframework.stereotype.Component;
import vip.changpeng.myi18n.domain.catalog.model.entity.KeyValidateBackEntity;
import vip.changpeng.myi18n.domain.catalog.model.entity.KeyValidateCommandEntity;
import vip.changpeng.myi18n.types.enums.ResponseCode;
import vip.changpeng.myi18n.types.exception.AppException;

import java.util.regex.Pattern;

/**
 * 词条命名校验：namespace.module.name，每段小写字母开头，仅含小写字母/数字/下划线。
 */
@Component
public class KeyFormatFilter implements IKeyRuleFilter {

    private static final Pattern SEGMENT = Pattern.compile("[a-z][a-z0-9_]{0,47}");

    @Override
    public void doFilter(KeyValidateCommandEntity command, KeyValidateBackEntity back) {
        command.setNamespace(requireSegment(command.getNamespace(), "namespace"));
        command.setModule(requireSegment(command.getModule(), "module"));
        command.setName(requireSegment(command.getName(), "name"));
        String fullKey = command.getNamespace() + "." + command.getModule() + "." + command.getName();
        if (fullKey.length() > 200) {
            throw new AppException(ResponseCode.INVALID_KEY_FORMAT, "key too long: " + fullKey.length());
        }
        if (command.getDescription() != null) {
            command.setDescription(command.getDescription().trim());
        }
        if (command.getContext() != null) {
            command.setContext(command.getContext().trim());
        }
    }

    private static String requireSegment(String value, String field) {
        String v = value == null ? "" : value.trim();
        if (!SEGMENT.matcher(v).matches()) {
            throw new AppException(ResponseCode.INVALID_KEY_FORMAT,
                    field + " must match [a-z][a-z0-9_]{0,47}, got: " + value);
        }
        return v;
    }
}
