package com.mental.context;

import com.mental.common.BusinessException;

/**
 * 当前请求用户上下文（基于 ThreadLocal，须在请求结束时 clear）
 */
public final class UserContext {

    private static final ThreadLocal<Long> currentUser = new ThreadLocal<>();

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

    public static void clear() {
        currentUser.remove();
    }
}
