package com.example.soap.ws.client;

import com.example.soap.ws.stub.Acknowledgement;
import com.example.soap.ws.stub.CustomerRequest;
import org.springframework.stereotype.Service;
import org.springframework.ws.client.core.WebServiceTemplate;

@Service
public class SoapClient {
    private final WebServiceTemplate webServiceTemplate;

    public SoapClient(WebServiceTemplate webServiceTemplate) {
        this.webServiceTemplate = webServiceTemplate;
    }

    public Acknowledgement getLoanStatus(CustomerRequest request) {
        Object response = webServiceTemplate.marshalSendAndReceive(request);
        if (!(response instanceof Acknowledgement acknowledgement)) {
            throw new IllegalStateException("La réponse SOAP reçue n'est pas un Acknowledgement.");
        }
        return acknowledgement;
    }
}
