package com.sp.accounts.publisher;

import com.sp.accounts.dto.AccountsMsgDTO;
import com.sp.accounts.entity.EventMessage;
import com.sp.accounts.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@RequiredArgsConstructor
@Component
@EnableScheduling
public class AccountPublisher {

    private static final Logger logger = LoggerFactory.getLogger(AccountPublisher.class);
    private final StreamBridge streamBridge;
    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    @Scheduled(fixedDelay = 20000)
    public void publishPending() {
        List<EventMessage> events = outboxRepository.findByStatus("PENDING");
        for (EventMessage e : events) {
            boolean result = streamBridge.
                    send("sendcommunication-out-0", objectMapper.readValue(e.getAccountsMsgDTO(), AccountsMsgDTO.class));
            logger.info("Is messages send successfully triggered: {}", result);
            e.setStatus("SENT");
            outboxRepository.save(e);
        }
    }

}
