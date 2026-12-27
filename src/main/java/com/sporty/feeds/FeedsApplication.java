package com.sporty.feeds;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;

/** Leaves out Spring's default user, because callers use API keys and its password would be logged. */
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class FeedsApplication {

    public static void main(String[] args) {
        SpringApplication.run(FeedsApplication.class, args);
    }
}
