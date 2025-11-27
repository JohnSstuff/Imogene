package uk.ac.kent.imogenegateway;

import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.loadbalancer.*;
import org.springframework.cloud.loadbalancer.core.ReactorLoadBalancer;
import org.springframework.cloud.loadbalancer.core.ReactorServiceInstanceLoadBalancer;
import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;
import org.springframework.cloud.loadbalancer.support.LoadBalancerClientFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.reactive.ServerHttpRequest;
import reactor.core.publisher.Mono;

import java.util.Objects;

@Configuration
public class LoadBalancerConfig {

    @Bean
    public ReactorLoadBalancer<ServiceInstance> gaServiceLoadBalancer(
            LoadBalancerClientFactory factory) {

        String serviceId = "imogene-ga-service"; // Must match Eureka name

        return new SessionStickyLoadBalancer(
                factory.getLazyProvider(serviceId, ServiceInstanceListSupplier.class),
                serviceId
        );
    }

    static class SessionStickyLoadBalancer implements ReactorServiceInstanceLoadBalancer {

        private final ObjectProvider<ServiceInstanceListSupplier> supplier;
        private final String serviceId;

        public SessionStickyLoadBalancer(
                ObjectProvider<ServiceInstanceListSupplier> supplier,
                String serviceId) {
            this.supplier = supplier;
            this.serviceId = serviceId;
        }

        @NotNull
        @Override
        public Mono<Response<ServiceInstance>> choose(Request request) {

            String sessionId = null;

            if (request.getContext() instanceof DefaultRequestContext ctx) {
                Object clientRequest = ctx.getClientRequest();

                if (clientRequest instanceof ServerHttpRequest httpRequest) {
                    sessionId = httpRequest.getQueryParams().getFirst("sessionId");
                }
            }

            final String sid = sessionId;

            return Objects.requireNonNull(supplier.getIfAvailable()).get().next().map(instances -> {
                if (instances.isEmpty()) {
                    return new EmptyResponse();
                }

                // Sticky routing
                if (sid != null) {
                    int idx = Math.abs(sid.hashCode() % instances.size());
                    return new DefaultResponse(instances.get(idx));
                }

                // Default RoundRobin (supplier rotates list each call)
                return new DefaultResponse(instances.getFirst());
            });
        }
    }
}
