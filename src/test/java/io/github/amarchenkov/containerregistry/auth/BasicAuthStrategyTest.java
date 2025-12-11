package io.github.amarchenkov.containerregistry.auth;

import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.core5.http.HttpHeaders;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BasicAuthStrategyTest {

	@Test
	@DisplayName("Basic auth header")
	void shouldAddAuthHeaderToRequest() {
		AuthStrategy strategy = AuthStrategy.of(AuthInfo.basic("user", "password"));
		var request = new HttpGet("URL");

		strategy.apply(request);

		assertTrue(request.containsHeader(HttpHeaders.AUTHORIZATION));
		assertEquals("Basic dXNlcjpwYXNzd29yZA==", request.getFirstHeader(HttpHeaders.AUTHORIZATION).getValue());

	}
}