package com.lmalecic.iis.backend.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.web.SecurityFilterChain

@Configuration
class SecurityConfiguration {

    /*
    WARNING: Remove this once we actually get to implementing Security
     */
    @Bean
    fun noSecurityFilterChain(http: HttpSecurity): SecurityFilterChain = http
        .authorizeHttpRequests { requests ->
            requests.requestMatchers("/api/**").permitAll()
        }
        .csrf { it.disable() }
        .build()
}