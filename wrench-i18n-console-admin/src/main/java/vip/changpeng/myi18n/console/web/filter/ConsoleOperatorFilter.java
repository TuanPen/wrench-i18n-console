package vip.changpeng.myi18n.console.web.filter;

import vip.changpeng.myi18n.console.common.utils.SecurityUtils;
import vip.changpeng.myi18n.console.common.utils.StringUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;

/**
 * 国际化管理接口未显式传 X-Operator 时，用当前登录用户名补齐，保证审计记录操作人。
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 20)
public class ConsoleOperatorFilter extends OncePerRequestFilter {

    private static final String ADMIN_PREFIX = "/api/v1/admin/";
    private static final String OPERATOR_HEADER = "X-Operator";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (!request.getRequestURI().startsWith(ADMIN_PREFIX)
                || StringUtils.isNotEmpty(request.getHeader(OPERATOR_HEADER))) {
            chain.doFilter(request, response);
            return;
        }
        String operator = currentUsername();
        if (operator == null) {
            chain.doFilter(request, response);
            return;
        }
        chain.doFilter(new OperatorRequestWrapper(request, operator), response);
    }

    private String currentUsername() {
        try {
            return SecurityUtils.getUsername();
        } catch (Exception e) {
            return null;
        }
    }

    private static final class OperatorRequestWrapper extends HttpServletRequestWrapper {
        private final String operator;

        private OperatorRequestWrapper(HttpServletRequest request, String operator) {
            super(request);
            this.operator = operator;
        }

        @Override
        public String getHeader(String name) {
            if (OPERATOR_HEADER.equalsIgnoreCase(name)) {
                return operator;
            }
            return super.getHeader(name);
        }

        @Override
        public Enumeration<String> getHeaders(String name) {
            if (OPERATOR_HEADER.equalsIgnoreCase(name)) {
                return Collections.enumeration(Collections.singletonList(operator));
            }
            return super.getHeaders(name);
        }
    }
}
