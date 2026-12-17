package se.kaa.traininglog;

import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Viewport;
import com.vaadin.flow.theme.Theme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
@Theme("traininglog")
@Viewport("width=device-width, initial-scale=1, viewport-fit=cover")
public class TrainingLogApplication implements AppShellConfigurator {

    public static void main(String[] args) {
        SpringApplication.run(TrainingLogApplication.class, args);
    }
}
