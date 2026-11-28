package br.com.encomendas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SpringBootApplication
public class GestaoEncomendasApplication {

    private static final Logger LOGGER = LoggerFactory.getLogger(GestaoEncomendasApplication.class);

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(GestaoEncomendasApplication.class, args);
        String port = context.getEnvironment().getProperty("local.server.port",
                context.getEnvironment().getProperty("server.port", "8080"));
        LOGGER.info("Painel de gestão disponível em http://localhost:{}/", port);
    }
}
