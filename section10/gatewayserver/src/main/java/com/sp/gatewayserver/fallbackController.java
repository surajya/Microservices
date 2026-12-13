package com.sp.gatewayserver;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
public class fallbackController {

    @GetMapping("/contact-support")
    public Mono<String> getContactSupport() {
        return Mono.just("Error occured : wait for some time or contact support");
    }
}
