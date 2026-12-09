package com.dcp.api_gateway;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;

@SpringBootTest(properties = {
		"eureka.client.enabled=false",
		"spring.cloud.discovery.enabled=false",
		"spring.cloud.gateway.server.webflux.discovery.locator.enabled=false"
})
class ApiGatewayApplicationTests {

	@Autowired
	private RouteLocator routeLocator;

	@Test
	@Tag("build-context")
	@DisplayName("API Gateway WebFlux context loads")
	void contextLoads() {
		assertThat(routeLocator).isNotNull();
	}

	@Test
	@Tag("routing-config")
	@DisplayName("All 3 VoltSlot routes map to expected lb:// services")
	void gatewayRoutesConfiguredForAllDomainServices() {
		List<Route> routes = routeLocator.getRoutes().collectList().block();

		assertThat(routes).isNotNull();
		assertThat(routes)
				.extracting(Route::getId)
				.contains(
						"charger-slot-route",
						"grid-pricing-route",
						"session-billing-route"
				);

		assertThat(routes)
				.filteredOn(r -> r.getId().equals("charger-slot-route"))
				.first()
				.satisfies(r -> assertThat(r.getUri().toString()).isEqualTo("lb://charger-slot-service"));

		assertThat(routes)
				.filteredOn(r -> r.getId().equals("grid-pricing-route"))
				.first()
				.satisfies(r -> assertThat(r.getUri().toString()).isEqualTo("lb://grid-pricing-service"));

		assertThat(routes)
				.filteredOn(r -> r.getId().equals("session-billing-route"))
				.first()
				.satisfies(r -> assertThat(r.getUri().toString()).isEqualTo("lb://session-billing-service"));
	}
}
