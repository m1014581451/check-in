package org.example.checkin.common.context;

import org.example.checkin.model.entity.User;

// 线程局部变量，存储当前请求的openid
public class UserContext {
    private static ThreadLocal<User> UserThreadLocal = new ThreadLocal<>();

    public static void setUser(User user) {
        UserThreadLocal.set(user);
    }

    public static User getUser() {
        return UserThreadLocal.get();
    }

    public static void clear() {
        UserThreadLocal.remove();
    }
}