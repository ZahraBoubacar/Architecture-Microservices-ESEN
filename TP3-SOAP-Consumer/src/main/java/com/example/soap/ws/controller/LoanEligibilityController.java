package com.example.soap.ws.controller;

import com.example.soap.ws.client.SoapClient;
import com.example.soap.ws.dto.LoanRequestDto;
import com.example.soap.ws.stub.Acknowledgement;
import com.example.soap.ws.stub.CustomerRequest;
import com.example.soap.ws.stub.EmploymentMode;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@RestController
@RequestMapping
public class LoanEligibilityController {
    private final SoapClient soapClient;

    public LoanEligibilityController(SoapClient soapClient) {
        this.soapClient = soapClient;
    }

    @PostMapping(value = "/getLoanStatus", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public Acknowledgement getLoanStatus(@Valid @RequestBody LoanRequestDto dto) {
        CustomerRequest request = new CustomerRequest();
        request.setCustomerName(dto.getCustomerName());
        request.setAge(dto.getAge());
        request.setYearlyIncome(dto.getYearlyIncome());
        request.setCibilScore(dto.getCibilScore());
        try {
            request.setEmploymentMode(EmploymentMode.fromValue(dto.getEmploymentMode().trim().toUpperCase(Locale.ROOT)));
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "employmentMode doit être GOV, SALARIED, SELF_EMPLOYED ou UNEMPLOYED.");
        }
        if (dto.getRequestedAmount() != null) request.setRequestedAmount(dto.getRequestedAmount());
        if (dto.getTenureMonths() != null) request.setTenureMonths(dto.getTenureMonths());
        return soapClient.getLoanStatus(request);
    }
}
