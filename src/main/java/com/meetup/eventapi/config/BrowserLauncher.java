package com.meetup.eventapi.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.awt.Desktop;
import java.net.URI;

@Configuration
public class BrowserLauncher {

    @Bean
    public CommandLineRunner openBrowser() {
        return args -> {
            String url = "http://localhost:8081";

            try {
                String containerEnv = System.getenv("DOTNET_RUNNING_IN_CONTAINER");
                String dockerEnv = System.getenv("container");

                if (containerEnv != null || dockerEnv != null) {
                    return;
                }

                Thread.sleep(2000);

                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().browse(new URI(url));
                }
            } catch (Exception e) {
                System.out.println("Unable to open browser: " + e.getMessage());
            }
        };
    }
}