package com.rbac.rbac_engine_api.interceptor;

import com.rbac.rbac_engine_api.exception.RbacAccessDeniedException;
import com.rbac.rbac_engine_api.exception.UnauthenticatedException;
import com.rbac.rbac_engine_api.model.Access;
import com.rbac.rbac_engine_api.model.User;
import com.rbac.rbac_engine_api.repository.AccessRepository;
import com.rbac.rbac_engine_api.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.http.server.PathContainer;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.util.pattern.PathPattern;
import org.springframework.web.util.pattern.PathPatternParser;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class RbacInterceptor implements HandlerInterceptor {

    private static final String USER_ID_HEADER = "X-User-Id";
    private static final Set<String> WHITELIST = Set.of("/api/health", "/error");
    private static final String KEY_SEPARATOR = ":";
    private static final PathPatternParser PATTERN_PARSER = new PathPatternParser();

    private final UserRepository userRepository;
    private final AccessRepository accessRepository;
    private final PermissionCache permissionCache;

    public RbacInterceptor(UserRepository userRepository, AccessRepository accessRepository,
                           PermissionCache permissionCache) {

        this.userRepository = userRepository;
        this.accessRepository = accessRepository;
        this.permissionCache = permissionCache;

    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String path = request.getRequestURI();

        if (WHITELIST.contains(path)) {
            return true;
        }

        Long userId = resolveUserId(request);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UnauthenticatedException("El usuario con ID " + userId + " no existe."));

        Long rolId = user.getRol().getIdRol();
        String method = request.getMethod();

        Set<String> methodUrlKeys = permissionCache.get(userId);
        if (methodUrlKeys == null) {
            methodUrlKeys = loadPermissionKeys(rolId);
            permissionCache.put(userId, rolId, methodUrlKeys);
        }

        if (hasMatchingPermission(method, path, methodUrlKeys)) {
            return true;
        }

        throw new RbacAccessDeniedException("Acceso denegado para " + method + " " + path +
                ": el rol no posee el permiso requerido.");
    }

    private Long resolveUserId(HttpServletRequest request) {
        String headerValue = request.getHeader(USER_ID_HEADER);
        if (headerValue == null || headerValue.isBlank()) {
            throw new UnauthenticatedException("Se requiere el header '" + USER_ID_HEADER + "'.");
        }
        try {
            return Long.valueOf(headerValue.trim());
        } catch (NumberFormatException e) {
            throw new UnauthenticatedException("El header '" + USER_ID_HEADER + "' debe ser un valor numérico.");
        }
    }

    private Set<String> loadPermissionKeys(Long rolId) {
        List<Access> accessList = accessRepository.findByRolIdRol(rolId);
        Set<String> keys = new HashSet<>();
        for (Access access : accessList) {
            String method = access.getPermission().getMethod().toUpperCase();
            String url = access.getPermission().getUrl();
            keys.add(method + KEY_SEPARATOR + url);
        }
        return keys;
    }

    private boolean hasMatchingPermission(String method, String path, Set<String> methodUrlKeys) {
        Map<HttpMethod, Set<PathPattern>> patternsByMethod = new HashMap<>();
        for (String key : methodUrlKeys) {
            int separatorIndex = key.indexOf(KEY_SEPARATOR);
            if (separatorIndex <= 0 || separatorIndex >= key.length() - 1) {
                continue;
            }
            HttpMethod httpMethod = HttpMethod.valueOf(key.substring(0, separatorIndex).trim());
            String urlPattern = key.substring(separatorIndex + 1).trim();
            patternsByMethod.computeIfAbsent(httpMethod, k -> new HashSet<>())
                    .add(PATTERN_PARSER.parse(urlPattern));
        }

        HttpMethod requestMethod = HttpMethod.valueOf(method);
        Set<PathPattern> patterns = patternsByMethod.get(requestMethod);
        if (patterns == null) {
            return false;
        }

        return patterns.stream().anyMatch(pattern -> pattern.matches(PathContainer.parsePath(path)));
    }
}
