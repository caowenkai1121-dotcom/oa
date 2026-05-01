package com.oa.aspect;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.oa.entity.SysOperationLog;
import com.oa.security.LoginUser;
import com.oa.service.SysOperationLogService;
import com.oa.utils.IpUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 操作日志切面
 */
@Aspect
@Component
public class OperationLogAspect {

    @Autowired
    private SysOperationLogService logService;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 切点：所有Controller
     */
    @Pointcut("execution(* com.oa.controller.*.*(..))")
    public void controllerPointcut() {}

    /**
     * 环绕通知
     */
    @Around("controllerPointcut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long startTime = System.currentTimeMillis();

        // 获取方法签名
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();

        // 获取类名和方法名
        String className = point.getTarget().getClass().getSimpleName();
        String methodName = method.getName();

        // 跳过不需要记录的方法
        if (shouldSkip(className, methodName)) {
            return point.proceed();
        }

        // 获取请求信息
        HttpServletRequest request = getRequest();
        String ip = request != null ? IpUtils.getIpAddr(request) : "未知";

        // 获取当前用户
        Long userId = null;
        String username = "匿名";
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof LoginUser) {
            LoginUser loginUser = (LoginUser) auth.getPrincipal();
            userId = loginUser.getUserId();
            username = loginUser.getUsername();
        }

        // 解析模块和操作
        String[] moduleAndOp = parseModuleAndOperation(className, methodName);
        String module = moduleAndOp[0];
        String operation = moduleAndOp[1];

        // 获取请求参数
        String params = getParams(point);

        // 执行方法
        Object result = null;
        Integer status = 1;
        String errorMsg = null;

        try {
            result = point.proceed();
        } catch (Throwable e) {
            status = 0;
            errorMsg = e.getMessage();
            throw e;
        } finally {
            long duration = System.currentTimeMillis() - startTime;

            // 记录日志（异步）
            try {
                SysOperationLog log = new SysOperationLog();
                log.setUserId(userId);
                log.setUsername(username);
                log.setModule(module);
                log.setOperation(operation);
                log.setMethod(className + "." + methodName);
                log.setParams(params);
                log.setIp(ip);
                log.setStatus(status);
                log.setErrorMsg(errorMsg);
                log.setDuration(duration);
                log.setCreateTime(LocalDateTime.now());
                logService.saveLog(log);
            } catch (Exception e) {
                // 日志记录失败不影响主流程
            }
        }

        return result;
    }

    private boolean shouldSkip(String className, String methodName) {
        // 跳过获取信息类方法
        return methodName.startsWith("get") ||
               methodName.startsWith("list") ||
               methodName.startsWith("page") ||
               methodName.startsWith("check") ||
               methodName.startsWith("export") ||
               methodName.equals("getUserInfo") ||
               methodName.equals("getMenus") ||
               methodName.equals("genPassword") ||
               className.equals("MonitorController"); // 监控控制器不记录日志
    }

    private String[] parseModuleAndOperation(String className, String methodName) {
        String module = "system";
        String operation = "query";

        // 根据类名解析模块
        if (className.contains("Auth")) {
            module = "auth";
        } else if (className.contains("User")) {
            module = "user";
        } else if (className.contains("Role")) {
            module = "role";
        } else if (className.contains("Permission")) {
            module = "permission";
        } else if (className.contains("Dept")) {
            module = "dept";
        } else if (className.contains("Position")) {
            module = "position";
        } else if (className.contains("Employee")) {
            module = "employee";
        } else if (className.contains("Approval") || className.contains("Flowable")) {
            module = "approval";
        } else if (className.contains("Leave")) {
            module = "leave";
        } else if (className.contains("Overtime")) {
            module = "overtime";
        } else if (className.contains("Travel")) {
            module = "travel";
        } else if (className.contains("Expense")) {
            module = "expense";
        } else if (className.contains("Purchase")) {
            module = "purchase";
        } else if (className.contains("Document")) {
            module = "document";
        } else if (className.contains("Schedule")) {
            module = "schedule";
        } else if (className.contains("Task")) {
            module = "task";
        } else if (className.contains("Meeting")) {
            module = "meeting";
        } else if (className.contains("File") || className.contains("Folder")) {
            module = "file";
        } else if (className.contains("Attendance")) {
            module = "attendance";
        } else if (className.contains("Salary")) {
            module = "salary";
        } else if (className.contains("Training")) {
            module = "training";
        } else if (className.contains("Invoice")) {
            module = "invoice";
        } else if (className.contains("Ledger")) {
            module = "ledger";
        } else if (className.contains("Asset")) {
            module = "asset";
        } else if (className.contains("Agent")) {
            module = "approval";
        }

        // 根据方法名解析操作
        if (methodName.startsWith("login")) {
            operation = "login";
        } else if (methodName.startsWith("logout")) {
            operation = "logout";
        } else if (methodName.startsWith("add") || methodName.startsWith("create") || methodName.startsWith("save")) {
            operation = "add";
        } else if (methodName.startsWith("update") || methodName.startsWith("edit") || methodName.startsWith("modify")) {
            operation = "update";
        } else if (methodName.startsWith("delete") || methodName.startsWith("remove")) {
            operation = "delete";
        } else if (methodName.startsWith("export")) {
            operation = "export";
        } else if (methodName.startsWith("import")) {
            operation = "import";
        } else if (methodName.startsWith("submit")) {
            operation = "submit";
        } else if (methodName.startsWith("approve")) {
            operation = "approve";
        } else if (methodName.startsWith("reject")) {
            operation = "reject";
        }

        return new String[]{module, operation};
    }

    private String getParams(ProceedingJoinPoint point) {
        try {
            MethodSignature signature = (MethodSignature) point.getSignature();
            String[] paramNames = signature.getParameterNames();
            Object[] args = point.getArgs();

            if (paramNames == null || args == null) {
                return null;
            }

            Map<String, Object> params = new HashMap<>();
            for (int i = 0; i < paramNames.length; i++) {
                Object arg = args[i];
                // 跳过不需要记录的参数
                if (arg instanceof HttpServletRequest ||
                    arg instanceof HttpServletResponse ||
                    arg instanceof MultipartFile) {
                    continue;
                }
                params.put(paramNames[i], arg);
            }

            if (params.isEmpty()) {
                return null;
            }

            String json = objectMapper.writeValueAsString(params);
            // 限制长度
            if (json.length() > 500) {
                json = json.substring(0, 500) + "...";
            }
            return json;
        } catch (Exception e) {
            return null;
        }
    }

    private HttpServletRequest getRequest() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attrs != null ? attrs.getRequest() : null;
    }
}
