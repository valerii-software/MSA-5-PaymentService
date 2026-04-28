package com.orchestrpay.payment.worker;

import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class NotifyCustomerWorker {

    private static final Logger log = LoggerFactory.getLogger(NotifyCustomerWorker.class);

    @JobWorker(type = "notifyCustomer")
    public void handle(final ActivatedJob job) {
        String paymentId = (String) job.getVariablesAsMap().get("paymentId");
        String status = (String) job.getVariablesAsMap().get("paymentStatus");
        String payerId = (String) job.getVariablesAsMap().get("payerId");

        log.info("NOTIFY_CUSTOMER | paymentId={}, payerId={}, status={} | Notification sent",
                paymentId, payerId, status);
    }
}
