package cl.brarriodigital.bff.client;

import java.util.function.Supplier;

import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.stereotype.Component;

@Component
public class DownstreamCallExecutor {

    private final CircuitBreakerFactory<?, ?> circuitBreakerFactory;

    public DownstreamCallExecutor(CircuitBreakerFactory<?, ?> circuitBreakerFactory) {
        this.circuitBreakerFactory = circuitBreakerFactory;
    }

    public <T> T execute(String circuitBreakerName, Supplier<T> call) {
        return circuitBreakerFactory.create(circuitBreakerName).run(call);
    }
}
