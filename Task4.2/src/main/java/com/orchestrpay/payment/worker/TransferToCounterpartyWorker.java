package com.orchestrpay.payment.worker;

import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class TransferToCounterpartyWorker {

    private static final Logger log = LoggerFactory.getLogger(TransferToCounterpartyWorker.class);

    @JobWorker(type = "transferToCounterparty")
    public Map<String, Object> handle(final ActivatedJob job) {
        String paymentId = (String) job.getVariablesAsMap().get("paymentId");
        Object amount = job.getVariablesAsMap().get("amount");
        String counterpartyId = (String) job.getVariablesAsMap().get("counterpartyId");

        log.info("TRANSFER_TO_COUNTERPARTY | paymentId={}, amount={}, counterpartyId={} | Transfer completed",
                paymentId, amount, counterpartyId);

        return Map.of("paymentStatus", "COMPLETED");
    }
}
