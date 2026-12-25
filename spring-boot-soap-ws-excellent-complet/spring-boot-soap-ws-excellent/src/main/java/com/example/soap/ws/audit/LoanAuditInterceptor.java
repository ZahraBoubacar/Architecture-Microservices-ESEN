package com.example.soap.ws.audit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ws.context.MessageContext;
import org.springframework.ws.server.EndpointInterceptor;

import java.util.UUID;

public class LoanAuditInterceptor implements EndpointInterceptor {

    private static final Logger log = LoggerFactory.getLogger(LoanAuditInterceptor.class);
    private static final String START_TIME_ATTR = "soap.startTime";
    private static final String CORRELATION_ID_ATTR = "soap.correlationId";

    @Override
    public boolean handleRequest(MessageContext messageContext, Object endpoint) {
        String correlationId = UUID.randomUUID().toString();
        messageContext.setProperty(START_TIME_ATTR, System.currentTimeMillis());
        messageContext.setProperty(CORRELATION_ID_ATTR, correlationId);
        log.info("[SOAP-IN] correlationId={} endpoint={}", correlationId, endpoint.getClass().getSimpleName());
        return true;
    }

    @Override
    public boolean handleResponse(MessageContext messageContext, Object endpoint) {
        logCompletion(messageContext, "OK");
        return true;
    }

    @Override
    public boolean handleFault(MessageContext messageContext, Object endpoint) {
        logCompletion(messageContext, "FAULT");
        return true;
    }

    @Override
    public void afterCompletion(MessageContext messageContext, Object endpoint, Exception ex) {
        if (ex != null) {
            log.error("[SOAP-ERROR] correlationId={} error={}",
                    messageContext.getProperty(CORRELATION_ID_ATTR), ex.getMessage());
        }
    }

    private void logCompletion(MessageContext messageContext, String status) {
        Object start = messageContext.getProperty(START_TIME_ATTR);
        Object corr = messageContext.getProperty(CORRELATION_ID_ATTR);
        long elapsed = (start instanceof Long s) ? (System.currentTimeMillis() - s) : -1;
        log.info("[SOAP-OUT] correlationId={} status={} durationMs={}", corr, status, elapsed);
    }
}
