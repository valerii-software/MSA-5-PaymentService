package com.orchestrpay.payment.worker;

import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class RefundFundsWorker {

    private static final Logger log = LoggerFactory.getLogger(RefundFundsWorker.class);

    @JobWorker(type = "refundFunds")
    public Map<String, Object> handle(final ActivatedJob job) {
        String paymentId = (String) job.getVariablesAsMap().get("paymentId");
        Object amount = job.getVariablesAsMap().get("amount");
        String payerId = (String) job.getVariablesAsMap().get("payerId");

        log.info("REFUND_FUNDS | paymentId={}, amount={}, payerId={} | Funds refunded to customer",
                paymentId, amount, payerId);

        return Map.of("paymentStatus", "REFUNDED");
    }
}
