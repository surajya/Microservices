package com.sp.accounts.services.impl;

import com.sp.accounts.constants.AccountConstant;
import com.sp.accounts.dto.AccountDto;
import com.sp.accounts.dto.AccountsMsgDTO;
import com.sp.accounts.dto.CustomerDto;
import com.sp.accounts.entity.Account;
import com.sp.accounts.entity.Customer;
import com.sp.accounts.exception.CustomerAlreadyExistException;
import com.sp.accounts.exception.ResourceNotFoundException;
import com.sp.accounts.mapper.AccountMapper;
import com.sp.accounts.mapper.CustomerMapper;
import com.sp.accounts.repository.AccountRepository;
import com.sp.accounts.repository.CustomerRepository;
import com.sp.accounts.services.IAccountServices;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class AccountServices implements IAccountServices {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private static final Logger logger = LoggerFactory.getLogger(AccountServices.class);
    private final MeterRegistry meterRegistry;
    private final StreamBridge streamBridge;

    @Override
    public void createAccount(CustomerDto customerDto) {
        logger.info("Create Account with mobile number: {}", customerDto.mobileNumber());
        Optional<Customer> optCustomer = customerRepository.findByMobileNumber(customerDto.mobileNumber());
        if (optCustomer.isPresent()) {
            logger.warn("Account already exists with mobile number: {}", customerDto.mobileNumber());
            throw new CustomerAlreadyExistException("Customer with mobile number " + customerDto.mobileNumber() + " already exist");
        }
        Customer savedCustomer = customerRepository.save(CustomerMapper.mapToCustomer(customerDto));
        logger.info("Account created successfully");
        Account newAccount = accountRepository.save(createAccountFromCustomerID(savedCustomer));
        meterRegistry.counter("accounts.operation", "operation", "created").increment();
        sendMessage(newAccount, savedCustomer);
    }

    private void sendMessage(Account account, Customer savedCustomer) {
        AccountsMsgDTO accountsMsgDTO = new AccountsMsgDTO(account.getAccountNumber(), savedCustomer.getName(), savedCustomer.getEmail(), savedCustomer.getMobileNumber());
        logger.info("Sending communication request for details: {}", accountsMsgDTO);
        boolean result = streamBridge.send("sendcommunication-out-0", accountsMsgDTO);
        logger.info("Is messages send successfully triggered: {}", result);
    }

    @Override
    public CustomerDto findAccount(String mobileNumber) {
        logger.info("Find Account with mobile number: {}", mobileNumber);
        Optional<Customer> optCustomer = customerRepository.findByMobileNumber(mobileNumber);
        if (optCustomer.isEmpty()) {
            logger.warn("Customer not found with mobile number: {}", mobileNumber);
            throw new ResourceNotFoundException("Customer", "mobileNumber", mobileNumber);
        }
        Customer customer = optCustomer.get();
        Optional<Account> account = accountRepository.findAccountByCustomerId(customer.getId());
        if (account.isEmpty()) {
            logger.warn("Account not found with customer ID: {}", customer.getId());
            throw new ResourceNotFoundException("Account", "customerID", customer.getId().toString());
        }
        logger.info("Account found successfully with customer ID: {}", customer.getId());
        CustomerDto customerDto = CustomerMapper.mapToCustomerDto(customer, AccountMapper.mapToAccountDto(account.get()));
        meterRegistry.counter("accounts.operation", "operation", "get").increment();
        return customerDto;
    }

    @Override
    public boolean updateAccount(CustomerDto customerDto) {
        AccountDto accountDto = customerDto.accountDto();
        if (accountDto != null) {
            logger.info("account is exist in customer record");
            Account account = accountRepository.findByAccountNumber(accountDto.accountNumber()).orElseThrow(() ->
                    new ResourceNotFoundException("Account", "AccountNumber", accountDto.accountNumber().toString())
            );
            logger.info("account found successfully");

            BeanUtils.copyProperties(accountDto, account);
            accountRepository.save(account);

            Customer customer = customerRepository.findById(account.getCustomerId()).orElseThrow(() ->
                    new ResourceNotFoundException("Customer", "CustomerId", account.getCustomerId().toString())
            );
            logger.info("Customer found successfully");

            BeanUtils.copyProperties(customerDto, customer);
            customerRepository.save(customer);
        }
        logger.info("Account updated successfully");
        meterRegistry.counter("accounts.operation", "operation", "updated").increment();
        return true;
    }

    @Override
    @Transactional
    public boolean deleteAccount(String mobileNumber) {
        boolean isUpdated = false;
        Optional<Customer> optCustomer = customerRepository.findByMobileNumber(mobileNumber);
        if (optCustomer.isEmpty()) {
            logger.warn("Customer not found during deletion with mobile number: {}", mobileNumber);
            throw new ResourceNotFoundException("Customer", "mobileNumber", mobileNumber);
        }
        logger.info("Customer found successfully");
        Customer customer = optCustomer.get();
        Optional<Account> account = accountRepository.findAccountByCustomerId(customer.getId());
        if (account.isEmpty()) {
            logger.warn("Account not found during deletion with customer ID: {}", customer.getId());
            throw new ResourceNotFoundException("Account", "customerID", customer.getId().toString());
        }
        logger.info("Account found successfully");
        accountRepository.deleteByAccountNumber(account.get().getAccountNumber());
        customerRepository.deleteById(account.get().getCustomerId());
        logger.info("Customer and account deleted successfully");
        meterRegistry.counter("accounts.operation", "operation", "deleted").increment();
        return true;
    }

    @Override
    public boolean updateCommunicationStatus(Long accountNumber) {
        boolean isUpdated = false;
        if(accountNumber != null) {
            logger.info("Update communication status for account with accountNumber: {}", accountNumber);
            Account account = accountRepository.findByAccountNumber(accountNumber).orElseThrow(
                    () -> new ResourceNotFoundException("Account", "AccountNumber", accountNumber.toString())
            );
            account.setCommunicationSw(true);
            accountRepository.save(account);
            isUpdated = true;
            logger.info("communication-SW updated successfully");
        }
        return isUpdated;
    }


    private Account createAccountFromCustomerID(Customer savedCustomer) {
        logger.info("creating account from customerID: {}", savedCustomer.getId());
        Long randomNumber = ThreadLocalRandom.current().nextLong(1000000000, 1990000060);
        return Account.builder()
                .accountNumber(randomNumber)
                .customerId(savedCustomer.getId())
                .accountType(AccountConstant.SAVINGS)
                .branchAddress(AccountConstant.ADDRESS)
                .build();
    }
}
