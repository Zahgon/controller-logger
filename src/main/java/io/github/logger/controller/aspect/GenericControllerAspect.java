package io.github.logger.controller.aspect;

import io.github.logger.controller.annotation.Logging;
import io.github.logger.controller.annotation.NoLogging;
import io.github.logger.controller.utils.JsonUtil;
import io.github.logger.controller.utils.RequestUtil;
import org.apache.commons.lang3.time.StopWatch;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.multipart.MultipartFile;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.lang.annotation.Annotation;

//@formatter:off
/**
 * This class is responsible for performing logging on Controller methods.
 * It used Spring AspectJ (not native Spring CGLib AOP) for weaving logging logic into matching controller methods.
 *
 * <p>This aspect uses two annotations - {@link Logging} and {@link NoLogging} to gain fine-grain control over
 * method logging behavior.
 *
 * @see <a href="http://docs.spring.io/spring/docs/current/spring-framework-reference/html/aop.html">
 *          Spring Documentation on Aspect Oriented Programming with Spring
 *      </a>
 */
//@formatter:on
@Aspect
public class GenericControllerAspect extends LoggerAspect implements ControllerAspect {

    @Nonnull
    private Logger LOG;

    @Nonnull
    private JsonUtil jsonUtil;

    @Nonnull
    private RequestUtil requestUtil;

    public GenericControllerAspect() {
        this(org.slf4j.LoggerFactory.getLogger(String.class), new JsonUtil(), new RequestUtil());
    }

    public GenericControllerAspect(@Nonnull Logger LOG, @Nonnull JsonUtil jsonUtil, @Nonnull RequestUtil requestUtil) {
        this.LOG = LOG;
        this.jsonUtil = jsonUtil;
        this.requestUtil = requestUtil;
    }

    @Pointcut("@annotation(io.github.logger.controller.annotation.Logging) " + "|| @target(io.github.logger.controller.annotation.Logging)")
    public void methodOrClassLoggingEnabledPointcut() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Pointcut("!@annotation(io.github.logger.controller.annotation.NoLogging)")
    public void methodLoggingNotDisabledPointcut() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Pointcut("within(@org.springframework.web.bind.annotation.RestController *) ||" + "within(@org.springframework.stereotype.Controller *)")
    public void allPublicControllerMethodsPointcut() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Around("allPublicControllerMethodsPointcut() " + "&& methodLoggingNotDisabledPointcut() " + "&& methodOrClassLoggingEnabledPointcut()")
    @Nullable
    public Object log(@Nonnull ProceedingJoinPoint proceedingJoinPoint) throws Throwable {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void logPreExecutionData(@Nonnull ProceedingJoinPoint proceedingJoinPoint, @Nullable RequestMapping methodRequestMapping) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void logPostExecutionData(@Nonnull ProceedingJoinPoint proceedingJoinPoint, @Nonnull StopWatch timer, @Nullable Object result, @Nonnull String returnType, @Nullable RequestMapping methodRequestMapping, @Nullable RequestMapping classRequestMapping) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @AfterThrowing(pointcut = "allPublicControllerMethodsPointcut() && " + "methodLoggingNotDisabledPointcut() && " + "methodOrClassLoggingEnabledPointcut()", throwing = "t")
    public void onException(@Nonnull JoinPoint joinPoint, @Nonnull Throwable t) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void serialize(@Nullable Object object, @Nonnull String objClassName, @Nonnull StringBuilder logMessage) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Generated name-value pair of method's formal arguments. Appends the generated string in provided StringBuilder
     *
     * @param argNames String[] containing method's formal argument names Order of names must correspond to order on arg
     *            values in argValues.
     * @param argValues String[] containing method's formal argument values. Order of values must correspond to order on
     *            arg names in argNames.
     * @param stringBuilder the StringBuilder to append argument data to.
     */
    private void logFunctionArguments(@Nonnull String[] argNames, @Nonnull Object[] argValues, @Nonnull StringBuilder stringBuilder, @Nonnull Annotation[][] annotations, @Nullable RequestMapping methodRequestMapping) {
        boolean someArgNeedsSerialization = false;
        if (methodRequestMapping != null) {
            for (String consumes : methodRequestMapping.consumes()) {
                if (consumes.equals(MediaType.APPLICATION_JSON_VALUE)) {
                    someArgNeedsSerialization = true;
                    break;
                }
            }
        }
        stringBuilder.append(" called with arguments: ");
        for (int i = 0, length = argNames.length; i < length; ++i) {
            boolean needsSerialization = false;
            if (argValues[i] instanceof ByteArrayResource || argValues[i] instanceof MultipartFile) {
                needsSerialization = true;
            } else {
                if (someArgNeedsSerialization) {
                    // We only need to serialize a param if @RequestBody annotation is found.
                    for (Annotation annotation : annotations[i]) {
                        if (annotation instanceof RequestBody) {
                            needsSerialization = true;
                            break;
                        }
                    }
                }
            }
            stringBuilder.append(argNames[i]).append(": [");
            if (needsSerialization) {
                String argClassName = argValues[i] == null ? "NULL" : argValues[i].getClass().getName();
                serialize(argValues[i], argClassName, stringBuilder);
            } else {
                stringBuilder.append(getScrubbedValue(argNames[i], argValues[i]));
            }
            stringBuilder.append("]").append(i == (length - 1) ? "" : ", ");
        }
    }

    /**
     * Returns scrubbed value for a given arg name-value. The original arg value is returned
     * if data scrubbing is disabled.
     *
     * @param argName formal parameter name
     * @param argValue the parameter value
     * @return scrubbed value of argValue, or original value if data scrubbing is disabled
     */
    private Object getScrubbedValue(@Nonnull String argName, @Nullable Object argValue) {
        Object argValueToUse = argValue;
        if (enableDataScrubbing) {
            if (paramBlacklist.contains(argName.toLowerCase()) || (paramBlacklistRegex != null && paramBlacklistRegex.matcher(argName).matches())) {
                argValueToUse = scrubbedValue;
            }
        }
        return argValueToUse;
    }

    public void setLOG(@Nonnull Logger LOG) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setJsonUtil(@Nonnull JsonUtil jsonUtil) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRequestUtil(@Nonnull RequestUtil requestUtil) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
