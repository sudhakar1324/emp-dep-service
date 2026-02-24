package com.empdep.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ConfigLoadTest {
    @Autowired
    private ApplicationContext ctx;

    @Test
    void contextStartsAndBeansExist() {
        assertTrue(ctx.containsBean("securityConfig"));
        assertTrue(ctx.containsBean("userDetailsService"));
        assertTrue(ctx.containsBean("filterChain"));
        assertNotNull(ctx.getBean(DataLoader.class));
    }
}