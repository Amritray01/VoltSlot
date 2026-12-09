package com.dcp.api_gateway.filter;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class CorrelationFilterTest {

    private final CorrelationFilter filter = new CorrelationFilter();

    @Test
    @Tag("filter-unit")
    @DisplayName("Stage 1 [Filter Unit]: Generates X-Correlation-Id when missing")
    void generatesCorrelationIdWhenMissing() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/catalog/equipment").build()
        );
        AtomicReference<ServerWebExchange> forwarded = new AtomicReference<>();
        GatewayFilterChain chain = ex -> {
            forwarded.set(ex);
            return Mono.empty();
        };

        StepVerifier.create(filter.filter(exchange, chain)).verifyComplete();

        String forwardedId = forwarded.get().getRequest().getHeaders().getFirst(CorrelationFilter.CORRELATION_ID_HEADER);
        String responseId = exchange.getResponse().getHeaders().getFirst(CorrelationFilter.CORRELATION_ID_HEADER);

        assertThat(forwardedId).isNotBlank();
        assertThat(responseId).isEqualTo(forwardedId);
    }

    @Test
    @Tag("filter-unit")
    @DisplayName("Stage 1 [Filter Unit]: Preserves caller X-Correlation-Id")
    void preservesExistingCorrelationId() {
        String existingId = "corr-stage1-12345";
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/sessions")
                        .header(CorrelationFilter.CORRELATION_ID_HEADER, existingId)
                        .build()
        );
        AtomicReference<ServerWebExchange> forwarded = new AtomicReference<>();
        GatewayFilterChain chain = ex -> {
            forwarded.set(ex);
            return Mono.empty();
        };

        StepVerifier.create(filter.filter(exchange, chain)).verifyComplete();

        assertThat(forwarded.get().getRequest().getHeaders().getFirst(CorrelationFilter.CORRELATION_ID_HEADER))
                .isEqualTo(existingId);
        assertThat(exchange.getResponse().getHeaders().getFirst(CorrelationFilter.CORRELATION_ID_HEADER))
                .isEqualTo(existingId);
    }
}
