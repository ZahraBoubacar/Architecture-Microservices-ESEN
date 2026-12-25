package com.example.soap.ws.endpoint;

import com.example.soap.ws.config.SoapWSConfig;
import com.example.soap.ws.loaneligibility.Acknowledgement;
import com.example.soap.ws.loaneligibility.CustomerRequest;
import com.example.soap.ws.service.LoanEligibilityService;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

@Endpoint
public class LoanEligibilityIndicatorEndpoint {

    private final LoanEligibilityService service;

    public LoanEligibilityIndicatorEndpoint(LoanEligibilityService service) {
        this.service = service;
    }

    @PayloadRoot(namespace = SoapWSConfig.NAMESPACE_URI, localPart = "CustomerRequest")
    @ResponsePayload
    public Acknowledgement getLoanStatus(@RequestPayload CustomerRequest request) {
        return service.checkLoanEligibility(request);
    }
}
