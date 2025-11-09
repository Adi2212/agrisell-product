package com.agrisell.agrisell_product.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "auth-service", url = "http://localhost:9091/auth")
public interface AuthClient {

    // fetch user details by ID from Auth Service
    @GetMapping("/user/{id}")
    Map<String, Object> getUserById(@PathVariable("id") Long id);
}
