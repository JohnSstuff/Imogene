package uk.ac.kent.imogenegateway;

import com.netflix.discovery.DiscoveryClient;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;

import static org.mockito.Mockito.verifyNoInteractions;

@SpringBootTest
class ImogeneGatewayApplicationTests {

    @Mock
    private DiscoveryClient discoveryClient;

    @Test
    void contextLoads() {
        // Verify Spring context and routes load
        verifyNoInteractions(discoveryClient); // Ensure no calls on startup
    }
}
