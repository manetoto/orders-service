package com.hacom.orders.logging;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * @author Jose Manuel Gonzalez Quillo
 * @version 1.0
 * @since 2024-03-11
 * @package com.hacom.orders.logging
 * @class LogUtil
 */
public final class LogUtil {

    private LogUtil() {
    }

    public static Logger logger(Class<?> type) {
        return LogManager.getLogger(type);
    }

    public static void controllerRequest(Logger log, String action, Object request) {
        log.info("controller.request action={} request={}", action, request);
    }

    public static void controllerResponse(Logger log, String action, Object response) {
        log.info("controller.response action={} response={}", action, response);
    }

    public static void controllerError(Logger log, String action, Throwable error) {
        log.error("controller.error action={} error={}", action, error.toString(), error);
    }

    public static void serviceSuccess(Logger log, String action, Object result) {
        log.info("service.success action={} result={}", action, result);
    }

    public static void serviceError(Logger log, String action, Throwable error) {
        log.error("service.error action={} error={}", action, error.toString(), error);
    }

    public static void repositorySuccess(Logger log, String method, Object result) {
        log.info("repository.success method={} result={}", method, result);
    }

    public static void repositoryError(Logger log, String method, Throwable error) {
        log.error("repository.error method={} error={}", method, error.toString(), error);
    }
}
