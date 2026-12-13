package com.sp.accounts.services.impl;



import com.sp.accounts.controller.CustomerController;
import com.sp.accounts.dto.CardsDto;
import com.sp.accounts.dto.CustomerDetailsDto;
import com.sp.accounts.dto.LoansDto;
import com.sp.accounts.entity.Account;
import com.sp.accounts.entity.Customer;
import com.sp.accounts.exception.ResourceNotFoundException;
import com.sp.accounts.mapper.AccountMapper;
import com.sp.accounts.mapper.CustomerMapper;
import com.sp.accounts.repository.AccountRepository;
import com.sp.accounts.repository.CustomerRepository;
import com.sp.accounts.services.ICustomersService;
import com.sp.accounts.services.clients.CardsClient;
import com.sp.accounts.services.clients.LoansClient;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class CustomersServiceImpl implements ICustomersService {

    private AccountRepository accountsRepository;
    private CustomerRepository customerRepository;
    private CardsClient cardsClient;
    private LoansClient loansClient;
    private static final Logger logger = LoggerFactory.getLogger(CustomersServiceImpl.class);


    @Override
    public CustomerDetailsDto fetchCustomerDetails(String correlationId, String mobileNumber) {
        logger.debug("spybank-correlation-id found: {}", correlationId);
        Customer customer = customerRepository.findByMobileNumber(mobileNumber).orElseThrow(
                () -> new ResourceNotFoundException("Customer", "mobileNumber", mobileNumber)
        );
        Account accounts = accountsRepository.findAccountByCustomerId(customer.getId()).orElseThrow(
                () -> new ResourceNotFoundException("Account", "customerId", customer.getId().toString())
        );

        CustomerDetailsDto customerDetailsDto = CustomerMapper.mapToCustomerDetailsDto(customer, new CustomerDetailsDto());
        customerDetailsDto.setAccountsDto(AccountMapper.mapToAccountDto(accounts));

        ResponseEntity<LoansDto> loansDtoResponseEntity = loansClient.fetchLoanDetails(correlationId, mobileNumber);
        if(loansDtoResponseEntity != null) {
            customerDetailsDto.setLoansDto(loansDtoResponseEntity.getBody());
        }

        ResponseEntity<CardsDto> cardsDtoResponseEntity = cardsClient.fetchCardDetails(correlationId, mobileNumber);
        if(cardsDtoResponseEntity != null) {
            customerDetailsDto.setCardsDto(cardsDtoResponseEntity.getBody());
        }

        return customerDetailsDto;

    }
}
