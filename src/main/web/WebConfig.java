package web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import ui.CityController;

import java.util.Map;

@SpringBootApplication
public class WebConfig {

    private static volatile CityController sharedController;

    public static void launch(CityController controller, String[] args) {
        sharedController = controller;
        SpringApplication app = new SpringApplication(WebConfig.class);
        app.setDefaultProperties(Map.of("server.port", "8080"));
        app.setLogStartupInfo(false);
        app.setHeadless(false);
        app.run(args);
    }

    @Bean
    CityController cityController() {
        return sharedController;
    }
}
