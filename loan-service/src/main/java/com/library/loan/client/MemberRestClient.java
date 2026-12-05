package com.library.loan.client;

import com.library.loan.model.Member;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Communication synchrone (HTTP/REST via OpenFeign + Eureka) avec member-service. */
@FeignClient(name = "MEMBER-SERVICE")
public interface MemberRestClient {

    @GetMapping("/api/members/{id}")
    Member getMember(@PathVariable("id") Long id);
}
