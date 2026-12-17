package edu.jxust.assignment.config;
import edu.jxust.assignment.common.LogOperation;
import edu.jxust.assignment.common.UserContext;
import edu.jxust.assignment.entity.OperationLog;
import edu.jxust.assignment.mapper.OperationLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.*;
import java.util.Arrays;
@Aspect @Component
public class OperationLogAspect {
    private final OperationLogMapper logMapper;
    public OperationLogAspect(OperationLogMapper logMapper){this.logMapper=logMapper;}
    @Around("@annotation(logOperation)")
    public Object around(ProceedingJoinPoint point, LogOperation logOperation) throws Throwable {
        Object result = point.proceed();
        try {
            OperationLog log = new OperationLog();
            log.setUserId(UserContext.getUserId());
            log.setUsername(UserContext.getUsername());
            log.setOperation(logOperation.value());
            log.setMethod(point.getSignature().toShortString());
            log.setParams(Arrays.toString(point.getArgs()));
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) log.setIp(attrs.getRequest().getRemoteAddr());
            logMapper.insert(log);
        } catch (Exception ignored) {}
        return result;
    }
}
