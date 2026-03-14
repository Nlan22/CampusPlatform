package com.campus.sh.aspect;

import com.campus.sh.annotation.Log;
import com.campus.sh.entity.OperationLog;
import com.campus.sh.mapper.OperationLogMapper;
import com.campus.sh.util.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.ByteArrayOutputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 操作日志切面
 */
@Aspect
@Component
@Slf4j
public class LogAspect {

    @Autowired
    private OperationLogMapper operationLogMapper;

    @Around("@annotation(com.campus.sh.annotation.Log)")
    public Object recordLog(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = null;
        boolean success = true;

        // 获取@Log注解信息
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Log logAnnotation = signature.getMethod().getAnnotation(Log.class);
        String operation = logAnnotation.operation();
        String target = logAnnotation.target();

        // 获取当前登录用户信息（在方法执行前获取，确保认证上下文可用）
        String operator = "unknown";
        com.campus.sh.entity.User currentUser = SecurityUtils.currentUser();
        if (currentUser != null) {
            operator = currentUser.getNickname();
        } else if ("注册".equals(operation)) {
            // 注册操作时，从请求参数中获取用户信息
            Object[] args = joinPoint.getArgs();
            for (Object arg : args) {
                if (arg != null && arg.getClass().getName().equals("com.campus.sh.dto.RegisterRequest")) {
                    try {
                        // 使用反射获取phone和nickname字段
                        java.lang.reflect.Field phoneField = arg.getClass().getDeclaredField("phone");
                        phoneField.setAccessible(true);
                        String phone = (String) phoneField.get(arg);
                        
                        java.lang.reflect.Field nicknameField = arg.getClass().getDeclaredField("nickname");
                        nicknameField.setAccessible(true);
                        String nickname = (String) nicknameField.get(arg);
                        
                        if (nickname != null && !nickname.isEmpty()) {
                            operator = nickname;
                        } else {
                            operator = phone;
                        }
                        break;
                    } catch (Exception e) {
                        log.error("获取注册用户信息失败", e);
                    }
                }
            }
        }

        try {
            result = joinPoint.proceed();
            return result;
        } catch (Exception e) {
            success = false;
            throw e; // 重新抛出异常，保证业务逻辑不受影响
        } finally {
            try {
                long costTime = System.currentTimeMillis() - startTime;

                // 构建操作详情
                StringBuilder details = new StringBuilder();
                details.append("方法: ").append(signature.getName()).append("\n");
                details.append("参数: ").append(serializeObject(joinPoint.getArgs())).append("\n");
                try {
                    details.append("返回: " + (success ? serializeObject(result) : "[异常]"));
                } catch (Exception e) {
                    details.append("返回: [无法序列化]");
                }

                // 获取IP地址
                String ipAddress = "unknown";
                HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
                if (request != null) {
                    ipAddress = request.getRemoteAddr();
                }

                // 构建操作日志对象
                OperationLog operateLog = new OperationLog();
                operateLog.setOperator(operator);
                operateLog.setOperation(operation);
                operateLog.setTarget(target);
                operateLog.setDetails(details.toString());
                operateLog.setIpAddress(ipAddress);
                operateLog.setCreatedAt(new Date());

                // 保存日志
                operationLogMapper.insert(operateLog);
                log.debug("操作日志记录成功, 操作人: {}, 操作: {}, 目标: {}",
                        operator, operation, target);
            } catch (Exception e) {
                log.error("记录操作日志失败", e);
            }
        }
    }

    /**
     * 序列化对象为字符串
     * @param obj 要序列化的对象
     * @return 序列化后的字符串
     */
    private String serializeObject(Object obj) {
        if (obj == null) {
            return "null";
        }
        if (obj.getClass().isArray()) {
            StringBuilder sb = new StringBuilder("[");
            Object[] array = (Object[]) obj;
            for (int i = 0; i < array.length; i++) {
                if (i > 0) {
                    sb.append(", ");
                }
                sb.append(serializeObject(array[i]));
            }
            sb.append("]");
            return sb.toString();
        }
        return obj.toString();
    }
}