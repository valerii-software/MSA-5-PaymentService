package com.orchestrpay.payment.controller;

import io.camunda.zeebe.client.ZeebeClient;
import io.camunda.zeebe.client.api.response.ProcessInstanceEvent;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final ZeebeClient zeebeClient;

    public PaymentController(ZeebeClient zeebeClient) {
        this.zeebeClient = zeebeClient;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> startPayment(@RequestBody Map<String, Object> request) {
        String paymentId = UUID.randomUUID().toString();

        Map<String, Object> variables = new HashMap<>();
        variables.put("paymentId", paymentId);
        variables.put("amount", request.getOrDefault("amount", 500));
        variables.put("payerId", request.getOrDefault("payerId", "user-1"));
        variables.put("counterpartyId", request.getOrDefault("counterpartyId", "merchant-1"));

        ProcessInstanceEvent event = zeebeClient.newCreateInstanceCommand()
                .bpmnProcessId("PaymentProcess")
                .latestVersion()
                .variables(variables)
                .send()
                .join();

        Map<String, Object> response = new HashMap<>();
        response.put("processInstanceKey", event.getProcessInstanceKey());
        response.put("paymentId", paymentId);
        response.put("status", "STARTED");

        return ResponseEntity.ok(response);
    }
}
