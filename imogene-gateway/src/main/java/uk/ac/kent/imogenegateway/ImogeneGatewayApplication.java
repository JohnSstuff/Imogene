package uk.ac.kent.imogenegateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class ImogeneGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ImogeneGatewayApplication.class, args);
    }

}
