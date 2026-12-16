package ru.sidey383.posting;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@org.springframework.context.annotation.Import(ru.sidey383.platform.TrustedHeadersConfiguration.class)
@org.springframework.scheduling.annotation.EnableScheduling
@SpringBootApplication
public class PostingServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(PostingServiceApplication.class, args);
    }
}
