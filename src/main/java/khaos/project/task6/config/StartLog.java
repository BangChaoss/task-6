package khaos.project.task6.config;

import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StartLog {

    private final Environment env;

    @EventListener(ApplicationReadyEvent.class)
    public void startUpURLLoger(){
        System.out.println("""
                http://localhost:"""+ env.getProperty("server.port", "8080")+"""
                        """
        );
    }
}
