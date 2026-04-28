package com.orchestrpay.payment.worker;

import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class CancelPaymentWorker {

    private static final Logger log = LoggerFactory.getLogger(CancelPaymentWorker.class);

    @JobWorker(type = "cancelPayment")
    public Map<String, Object> handle(final ActivatedJob job) {
        String paymentId = (String) job.getVariablesAsMap().get("paymentId");

        log.info("CANCEL_PAYMENT | paymentId={} | Payment cancelled", paymentId);

        return Map.of("paymentStatus", "CANCELLED");
    }
}
