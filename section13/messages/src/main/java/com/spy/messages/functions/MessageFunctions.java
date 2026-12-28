package com.spy.messages.functions;

import com.spy.messages.dto.AccountMessageDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Function;

@Configuration
public class MessageFunctions {

    private final Logger logger = LoggerFactory.getLogger(MessageFunctions.class);

    @Bean
    public Function<AccountMessageDTO, AccountMessageDTO> email() { // It's use to send email to endUser with account details.
        return accountMessageDTO -> {
            logger.info("send email with details: {}", accountMessageDTO);
            return accountMessageDTO;
        };
    }

    @Bean
    public Function<AccountMessageDTO, Long> sms() {   // It's used to ack to account that messages processed.
        return accountMessageDTO -> {
            logger.info("send sms with details: {}", accountMessageDTO);
            return accountMessageDTO.accountNumber();
        };
    }
}
