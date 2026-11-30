
package com.shailesh.policyservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient customerRestClient(@Value("${customer.service.base-url}") String customerServiceBaseUrl) {

        return RestClient.builder()
                .baseUrl(customerServiceBaseUrl)
                .build();
    }
}
