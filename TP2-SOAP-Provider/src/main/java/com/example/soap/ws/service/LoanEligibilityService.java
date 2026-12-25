package com.example.soap.ws.service;

import com.example.soap.ws.loaneligibility.Acknowledgement;
import com.example.soap.ws.loaneligibility.CustomerRequest;
import com.example.soap.ws.loaneligibility.EmploymentMode;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LoanEligibilityService {

    public Acknowledgement checkLoanEligibility(CustomerRequest request) {
        Acknowledgement response = new Acknowledgement();
        List<String> mismatches = response.getCriteriaMismatch();

        if (request.getCustomerName() == null || request.getCustomerName().isBlank()) {
            mismatches.add("Customer name is required.");
        }
        if (request.getCibilScore() < 300 || request.getCibilScore() > 900) {
            mismatches.add("CIBIL score must be within [300, 900].");
        }
        if (request.getAge() < 23 || request.getAge() > 60) {
            mismatches.add("Age must be between 23 and 60 years.");
        }
        if (request.getYearlyIncome() < 200_000L) {
            mismatches.add("Yearly income must be at least 200000.");
        }
        if (request.getCibilScore() >= 300 && request.getCibilScore() < 650) {
            mismatches.add("CIBIL score too low (< 650); retry in 6 months.");
        }
        if (request.getEmploymentMode() == EmploymentMode.UNEMPLOYED) {
            mismatches.add("Unemployed applicants are not eligible.");
        }

        if (!mismatches.isEmpty()) {
            response.setIsEligible(false);
            response.setRiskTier("REJECTED");
            response.setApprovedAmount(0L);
            response.setEstimatedInterestRate(0.0);
            response.setEstimatedMonthlyInstallment(0.0);
            return response;
        }

        double multiplier = switch (request.getEmploymentMode()) {
            case GOV -> 3.0;
            case SALARIED -> 2.5;
            case SELF_EMPLOYED -> 2.0;
            case UNEMPLOYED -> 0.0;
        };

        long maxCapacity = Math.round(request.getYearlyIncome() * multiplier);
        long requestedAmount = (request.getRequestedAmount() != null && request.getRequestedAmount() > 0)
                ? Math.min(request.getRequestedAmount(), maxCapacity)
                : Math.min(500_000L, maxCapacity);

        int tenure = (request.getTenureMonths() != null && request.getTenureMonths() > 0)
                ? request.getTenureMonths()
                : 60;

        double annualRate = (request.getCibilScore() >= 780 && request.getEmploymentMode() == EmploymentMode.GOV) ? 7.5
                : (request.getCibilScore() >= 720) ? 9.2
                : 11.8;

        double monthlyRate = annualRate / 12.0 / 100.0;
        double emi = (requestedAmount * monthlyRate * Math.pow(1 + monthlyRate, tenure))
                / (Math.pow(1 + monthlyRate, tenure) - 1);

        response.setIsEligible(true);
        response.setRiskTier(annualRate <= 8.0 ? "LOW_RISK" : annualRate <= 10.0 ? "MEDIUM_RISK" : "HIGH_RISK");
        response.setApprovedAmount(requestedAmount);
        response.setEstimatedInterestRate(annualRate);
        response.setEstimatedMonthlyInstallment(Math.round(emi * 100.0) / 100.0);
        return response;
    }
}
