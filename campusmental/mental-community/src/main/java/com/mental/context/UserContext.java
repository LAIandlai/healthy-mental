package com.mental.context;

import com.mental.common.BusinessException;

/**
 * 当前请求用户上下文（基于 ThreadLocal，须在请求结束时 clear）
 */
public final class UserContext {

    private static final ThreadLocal<Long> currentUser = new ThreadLocal<>();
    private static final ThreadLocal<String> currentRole = new ThreadLocal<>();

    private UserContext() {
    }

    public static void setUserId(Long userId) {
        currentUser.set(userId);
    }

    public static Long getUserId() {
        return currentUser.get();
    }

    public static Long requireUserId() {
        Long id = getUserId();
        if (id == null) {
            throw new BusinessException("请先登录");
        }
        return id;
    }

    public static void setRole(String role) {
        currentRole.set(role);
    }

    public static String getRole() {
        return currentRole.get();
    }

    public static String requireRole() {
        String role = getRole();
        if (role == null || role.isBlank()) {
            return "student";
        }
        return role;
    }

    /**
     * 判断当前用户是否为咨询师角色
     */
    public static boolean isCounselor() {
        return "counselor".equalsIgnoreCase(getRole());
    }

    /**
     * 判断当前用户是否为管理员角色
     */
    public static boolean isAdmin() {
        return "admin".equalsIgnoreCase(getRole());
    }

    public static void clear() {
        currentUser.remove();
        currentRole.remove();
    }
}
