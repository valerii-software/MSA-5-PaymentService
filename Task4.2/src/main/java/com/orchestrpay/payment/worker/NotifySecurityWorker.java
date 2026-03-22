package com.orchestrpay.payment.worker;

import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class NotifySecurityWorker {

    private static final Logger log = LoggerFactory.getLogger(NotifySecurityWorker.class);

    @JobWorker(type = "notifySecurity")
    public void handle(final ActivatedJob job) {
        String paymentId = (String) job.getVariablesAsMap().get("paymentId");
        String fraudResult = (String) job.getVariablesAsMap().get("fraudResult");

        log.info("NOTIFY_SECURITY | paymentId={}, fraudResult={} | Security team notified about suspicious transaction",
                paymentId, fraudResult);
    }
}
