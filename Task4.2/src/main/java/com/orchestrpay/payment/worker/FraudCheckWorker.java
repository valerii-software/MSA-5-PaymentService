package com.orchestrpay.payment.worker;

import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class FraudCheckWorker {

    private static final Logger log = LoggerFactory.getLogger(FraudCheckWorker.class);

    @JobWorker(type = "fraudCheck")
    public Map<String, Object> handle(final ActivatedJob job) {
        String paymentId = (String) job.getVariablesAsMap().get("paymentId");
        Object amountObj = job.getVariablesAsMap().get("amount");
        int amount = (amountObj instanceof Number) ? ((Number) amountObj).intValue() : 0;

        String fraudResult;
        if (amount < 1000) {
            fraudResult = "APPROVE";
        } else if (amount < 5000) {
            fraudResult = "MANUAL_REVIEW";
        } else {
            fraudResult = "REJECT";
        }

        log.info("FRAUD_CHECK | paymentId={}, amount={} | Result: {}", paymentId, amount, fraudResult);

        return Map.of(
                "fraudResult", fraudResult,
                "paymentStatus", "FRAUD_CHECK"
        );
    }
}
