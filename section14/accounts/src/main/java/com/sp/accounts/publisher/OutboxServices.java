package com.sp.accounts.publisher;

import com.sp.accounts.dto.AccountsMsgDTO;
import com.sp.accounts.entity.Account;
import com.sp.accounts.entity.Customer;
import com.sp.accounts.entity.EventMessage;
import com.sp.accounts.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class OutboxServices {

    private static final Logger logger = LoggerFactory.getLogger(AccountPublisher.class);
    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public void saveEventMessage(Account account, Customer savedCustomer) {
        AccountsMsgDTO accountsMsgDTO = new AccountsMsgDTO(account.getAccountNumber(), savedCustomer.getName(), savedCustomer.getEmail(), savedCustomer.getMobileNumber());
        logger.info("Save eventMessage request for details: {}", accountsMsgDTO);
        EventMessage eventMessage = outboxRepository.save(EventMessage.builder()
                .accountsMsgDTO(objectMapper.writeValueAsString(accountsMsgDTO))
                .status("PENDING")
                .build()
        );
        logger.info("Event messages saved successfully: {}", eventMessage);
    }
}
