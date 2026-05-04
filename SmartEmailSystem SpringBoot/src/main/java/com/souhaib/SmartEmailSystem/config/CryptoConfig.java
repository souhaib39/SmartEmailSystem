package com.souhaib.SmartEmailSystem.config;

import com.souhaib.SmartEmailSystem.security.CryptoUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CryptoConfig {
    @Bean
    public CryptoUtil cryptoUtil() {
        return new CryptoUtil();
    }
}
