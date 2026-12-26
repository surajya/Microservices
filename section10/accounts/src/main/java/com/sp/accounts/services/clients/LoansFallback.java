package com.sp.accounts.services.clients;

import com.sp.accounts.dto.LoansDto;
import org.springframework.cloud.client.circuitbreaker.httpservice.HttpServiceFallback;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
@HttpServiceFallback(value= LoansFallback.class, group = "loans-group")
public class LoansFallback {

    public ResponseEntity<LoansDto> fetchLoanDetails(String correlationId, String mobileNumber){
        return null;
    }
}
