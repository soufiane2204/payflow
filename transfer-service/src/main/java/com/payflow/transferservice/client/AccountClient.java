package com.payflow.transferservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "account-service")
public interface AccountClient {

    @PostMapping("/api/accounts/{id}/withdraw")
    AccountDto withdraw(@PathVariable("id") Long id, @RequestBody AmountDto request);

    @PostMapping("/api/accounts/{id}/deposit")
    AccountDto deposit(@PathVariable("id") Long id, @RequestBody AmountDto request);
}