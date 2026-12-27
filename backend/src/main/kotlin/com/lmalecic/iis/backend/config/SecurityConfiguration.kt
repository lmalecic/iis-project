package com.lmalecic.iis.backend.config

import jakarta.servlet.DispatcherType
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
            requests.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
            requests.requestMatchers("/api/**").permitAll()
            requests.anyRequest().permitAll()
        }
        .csrf { it.disable() }
        .build()
}