package com.sp.accounts.function;

import com.sp.accounts.services.IAccountServices;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Consumer;

@Configuration
public class AccountFunction {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Bean
    public Consumer<Long> updateCommunication(IAccountServices accountService) {
        return accountNumber -> {
            logger.info("Receive accountNumber: {}  for updateCommunication", accountNumber);
            accountService.updateCommunicationStatus(accountNumber);
        };
    }
}
