package fr.gosim.bot.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class GosimBotApplication {
    public static void main(String[] args) {
        SpringApplication.run(GosimBotApplication.class, args);
    }
}
