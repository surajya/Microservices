package com.sp.gatewayserver.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
public class fallbackController {

    private static final Logger logger = LoggerFactory.getLogger(fallbackController.class);

    @GetMapping("/contact-support")
    public Mono<String> getContactSupport() {
        logger.info("Gateway fallback invoked; returning contact-support response");
        return Mono.just("Error occured : wait for some time or contact support");
    }
}
