package com.oneboi.websockettest.context;

import com.oneboi.websockettest.entity.User;
import com.oneboi.websockettest.utils.IsUtil;

public class AuthenticationContext {
    private static final ThreadLocal<User> currentUser = new ThreadLocal<>();
    private static final ThreadLocal<String> currentToken = new ThreadLocal<>();

    public static void setUser(User user) {
        currentUser.set(user);
    }

    public static User getUser() {
        User dynamicModel = currentUser.get();
        if (dynamicModel != null) {
            return dynamicModel;
        }
        //todo: 为什么没有获取到用户时设置为1
        dynamicModel = new User();
        dynamicModel.setId(1L);
        return dynamicModel;
    }

    public static void setToken(String token) {
        currentToken.set(token);
    }

    public static String getToken() {
        return currentToken.get();
    }

    public static String getUsername() {
        User user = getUser();
        if(IsUtil.isEmpty(user))
            return null;
        return user.getUserName();
    }

    public static Long getUserId() {
        User user = getUser();
        if(IsUtil.isEmpty(user))
            return null;
        return (Long)user.getId();
    }

    public static void clear() {
        currentUser.remove();
    }
}