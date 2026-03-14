package com.campus.sh.util;

import com.campus.sh.entity.User;
import com.campus.sh.security.LoginUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityUtils {
    private SecurityUtils() {
    }

    /**
     * 获取当前登录用户ID
     * @return 用户ID，未登录返回null
     */
    public static Long currentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser loginUser) {
            User user = loginUser.getUser();
            return user.getId();
        }
        return null;
    }

    /**
     * 获取当前登录用户信息
     * @return 用户信息，未登录返回null
     */
    public static User currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser loginUser) {
            return loginUser.getUser();
        }
        return null;
    }
    
    /**
     * 检查当前用户是否为管理员
     * @return 是否为管理员
     */
    public static boolean isAdmin() {
        User user = currentUser();
        return user != null && "ADMIN".equals(user.getRole());
    }
    
    /**
     * 检查当前用户是否为商品的卖家
     * @param userId 卖家ID
     * @return 是否为商品卖家
     */
    public static boolean isItemSeller(Long userId) {
        Long currentUserId = currentUserId();
        return currentUserId != null && currentUserId.equals(userId);
    }
    
    /**
     * 设置认证信息到上下文
     * @param username 用户名
     */
    public static void setAuthentication(String username) {
        // This method will be implemented based on your authentication mechanism
        // For now, we'll just log the action
        System.out.println("Setting authentication for user: " + username);
    }
    
    /**
     * 清除认证上下文
     */
    public static void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }
}
