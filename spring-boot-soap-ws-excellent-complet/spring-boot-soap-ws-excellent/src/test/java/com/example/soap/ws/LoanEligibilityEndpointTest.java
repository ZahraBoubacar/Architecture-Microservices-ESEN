package com.example.soap.ws;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.ws.test.server.MockWebServiceClient;
import org.springframework.xml.transform.StringSource;

import java.util.Map;

import static org.springframework.ws.test.server.RequestCreators.withPayload;
import static org.springframework.ws.test.server.ResponseMatchers.noFault;
import static org.springframework.ws.test.server.ResponseMatchers.clientOrSenderFault;
import static org.springframework.ws.test.server.ResponseMatchers.xpath;

@SpringBootTest
class LoanEligibilityEndpointTest {

    @Autowired
    private ApplicationContext applicationContext;

    private MockWebServiceClient mockClient;

    private static final Map<String, String> NS = Map.of(
            "ns", "http://www.example.com/soap/ws/loanEligibility"
    );

    @BeforeEach
    void setUp() {
        this.mockClient = MockWebServiceClient.createClient(applicationContext);
    }

    @Test
    void shouldApproveEligibleGovCustomer() {
        StringSource requestPayload = new StringSource(
                "<ns:CustomerRequest xmlns:ns=\"http://www.example.com/soap/ws/loanEligibility\">" +
                "  <ns:customerName>Amine</ns:customerName>" +
                "  <ns:age>38</ns:age>" +
                "  <ns:yearlyIncome>350000</ns:yearlyIncome>" +
                "  <ns:cibilScore>810</ns:cibilScore>" +
                "  <ns:employmentMode>GOV</ns:employmentMode>" +
                "  <ns:requestedAmount>400000</ns:requestedAmount>" +
                "  <ns:tenureMonths>48</ns:tenureMonths>" +
                "</ns:CustomerRequest>"
        );

        mockClient.sendRequest(withPayload(requestPayload))
                .andExpect(noFault())
                .andExpect(xpath(
                        "//*[local-name()='Acknowledgement']/*[local-name()='isEligible']",
                        NS
                ).evaluatesTo(true))
                .andExpect(xpath(
                        "//*[local-name()='Acknowledgement']/*[local-name()='riskTier']",
                        NS
                ).evaluatesTo("LOW_RISK"))
                .andExpect(xpath(
                        "//*[local-name()='Acknowledgement']/*[local-name()='approvedAmount']",
                        NS
                ).evaluatesTo(400000));
    }

    @Test
    void shouldRejectUnemployedCustomerWithLowCibil() {
        StringSource requestPayload = new StringSource(
                "<ns:CustomerRequest xmlns:ns=\"http://www.example.com/soap/ws/loanEligibility\">" +
                "  <ns:customerName>Sami</ns:customerName>" +
                "  <ns:age>20</ns:age>" +
                "  <ns:yearlyIncome>100000</ns:yearlyIncome>" +
                "  <ns:cibilScore>500</ns:cibilScore>" +
                "  <ns:employmentMode>UNEMPLOYED</ns:employmentMode>" +
                "</ns:CustomerRequest>"
        );

        mockClient.sendRequest(withPayload(requestPayload))
                .andExpect(noFault())
                .andExpect(xpath(
                        "//*[local-name()='Acknowledgement']/*[local-name()='isEligible']",
                        NS
                ).evaluatesTo("false"))
                .andExpect(xpath(
                        "//*[local-name()='Acknowledgement']/*[local-name()='riskTier']",
                        NS
                ).evaluatesTo("REJECTED"))
                .andExpect(xpath(
                        "//*[local-name()='Acknowledgement']/*[local-name()='approvedAmount']",
                        NS
                ).evaluatesTo(0))
                .andExpect(xpath(
                        "count(//*[local-name()='Acknowledgement']/*[local-name()='CriteriaMismatch'])",
                        NS
                ).evaluatesTo(4.0));
    }

    @Test
    void shouldReturnSoapFaultForEmploymentModeOutsideXsdEnumeration() {
        StringSource requestPayload = new StringSource(
                "<ns:CustomerRequest xmlns:ns=\"http://www.example.com/soap/ws/loanEligibility\">" +
                "  <ns:customerName>Leila</ns:customerName>" +
                "  <ns:age>35</ns:age>" +
                "  <ns:yearlyIncome>300000</ns:yearlyIncome>" +
                "  <ns:cibilScore>750</ns:cibilScore>" +
                "  <ns:employmentMode>FREELANCE</ns:employmentMode>" +
                "</ns:CustomerRequest>"
        );

        mockClient.sendRequest(withPayload(requestPayload))
                .andExpect(clientOrSenderFault());
    }
}
