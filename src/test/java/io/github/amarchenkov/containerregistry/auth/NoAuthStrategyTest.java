package io.github.amarchenkov.containerregistry.auth;

import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NoAuthStrategyTest {

	@Test
	@DisplayName("No auth strategy adds no header")
	void shouldNotAddExtraHeaders() {
		var strategy = AuthStrategy.of(null);
		var request = new HttpGet("URL");
		strategy.apply(request);

		assertEquals(0, request.getHeaders().length);
	}

}