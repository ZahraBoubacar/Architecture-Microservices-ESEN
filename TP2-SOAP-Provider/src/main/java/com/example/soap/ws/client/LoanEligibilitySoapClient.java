package com.example.soap.ws.client;

import com.example.soap.ws.config.SoapWSConfig;
import com.example.soap.ws.loaneligibility.Acknowledgement;
import com.example.soap.ws.loaneligibility.CustomerRequest;
import org.springframework.ws.client.core.support.WebServiceGatewaySupport;
import org.springframework.ws.soap.client.core.SoapActionCallback;

public class LoanEligibilitySoapClient extends WebServiceGatewaySupport {

    public Acknowledgement evaluateLoan(String wsUri, CustomerRequest request) {
        return (Acknowledgement) getWebServiceTemplate().marshalSendAndReceive(
                wsUri,
                request,
                new SoapActionCallback(SoapWSConfig.NAMESPACE_URI + "/CustomerRequest")
        );
    }
}
