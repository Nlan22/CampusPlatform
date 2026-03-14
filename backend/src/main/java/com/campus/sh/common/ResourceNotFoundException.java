package com.campus.sh.common;

/**
 * 资源不存在异常，用于处理请求的资源不存在的情况
 */
public class ResourceNotFoundException extends RuntimeException {
    
    /**
     * 构造函数
     * @param message 异常信息
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
    
    /**
     * 构造函数
     * @param resourceName 资源名称
     * @param id 资源ID
     */
    public ResourceNotFoundException(String resourceName, Long id) {
        super(resourceName + " not found with id: " + id);
    }
}