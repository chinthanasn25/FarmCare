package com.farming;

import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.server.PWA;
import com.vaadin.flow.theme.Theme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the FarmCare Pesticide Usage Advisory and Farming Awareness Organic System.
 */
@SpringBootApplication
@Theme("farmcare")
@PWA(name = "FarmCare - Smart Farming & Pesticide Advisory", shortName = "FarmCare")
public class FarmCareApplication implements AppShellConfigurator {

    public static void main(String[] args) {
        SpringApplication.run(FarmCareApplication.class, args);
    }
}
