package com.dcp.eureka_server;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import com.netflix.eureka.EurekaServerConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class EurekaServerApplicationTests {

	@LocalServerPort
	private int port;

	@Autowired
	private ApplicationContext context;

	@Autowired
	private Environment environment;

	@Test
	@Tag("build-context")
	@DisplayName("Stage 1 [Build & Context]: Eureka Server context and marker bean load")
	void contextLoadsAndMarkerPresent() {
		assertThat(context.getBeansOfType(EurekaServerConfig.class)).isNotEmpty();
		assertThat(environment.getProperty("eureka.client.register-with-eureka", Boolean.class)).isFalse();
		assertThat(environment.getProperty("eureka.client.fetch-registry", Boolean.class)).isFalse();
	}

	@Test
	@Tag("discovery-health")
	@DisplayName("Stage 1 [Discovery Health]: Actuator health endpoint returns UP")
	void actuatorHealthEndpointIsUp() throws Exception {
		HttpClient client = HttpClient.newHttpClient();
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create("http://localhost:" + port + "/actuator/health"))
				.GET()
				.build();

		HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

		assertThat(response.statusCode()).isEqualTo(200);
		assertThat(response.body()).contains("\"status\":\"UP\"");
	}
}
