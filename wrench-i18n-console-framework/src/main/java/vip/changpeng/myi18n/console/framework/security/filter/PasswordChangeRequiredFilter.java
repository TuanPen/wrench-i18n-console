package vip.changpeng.myi18n.console.framework.security.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import vip.changpeng.myi18n.console.common.core.domain.model.LoginUser;

import java.io.IOException;

/**
 * 首次登录（或管理员重置密码后）强制改密：仅放行获取用户信息、路由与修改密码接口，其余请求返回 403。
 */
public class PasswordChangeRequiredFilter extends OncePerRequestFilter {

    private static final String FORBIDDEN_BODY =
            "{\"code\":403,\"msg\":\"首次登录必须修改初始密码\"}";

    private static final String[] ALLOWED_PREFIXES = {
            "/getInfo", "/getRouters", "/logout", "/captchaImage", "/login", "/register",
            "/system/user/profile"
    };

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof LoginUser loginUser)) {
            chain.doFilter(request, response);
            return;
        }
        boolean forceChange = loginUser.getUser() != null && loginUser.getUser().getPwdUpdateDate() == null;
        if (!forceChange || isAllowed(request.getRequestURI())) {
            chain.doFilter(request, response);
            return;
        }
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(FORBIDDEN_BODY);
    }

    private static boolean isAllowed(String uri) {
        if (uri == null) {
            return false;
        }
        for (String prefix : ALLOWED_PREFIXES) {
            if (uri.equals(prefix) || uri.startsWith(prefix + "/")) {
                return true;
            }
        }
        return false;
    }
}
