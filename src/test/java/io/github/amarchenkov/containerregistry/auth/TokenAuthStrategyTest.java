package io.github.amarchenkov.containerregistry.auth;

import io.github.amarchenkov.containerregistry.exceptions.BadCredentialsException;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.core5.http.HttpHeaders;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TokenAuthStrategyTest {

	@Test
	@DisplayName("Invalid token for choosing strategy")
	void shouldFailAsTokenIsBlank() {
		assertThrows(BadCredentialsException.class, () -> new TokenAuthStrategy(""));
	}

	@Test
	@DisplayName("Token auth adds Bearer header")
	void shouldAddAuthorizationHeader() {
		var strategy = AuthStrategy.of(AuthInfo.bearer("TOKEN"));
		var request = new HttpGet("URL");

		strategy.apply(request);

		assertTrue(request.containsHeader(HttpHeaders.AUTHORIZATION));
		assertEquals("Bearer TOKEN", request.getFirstHeader(HttpHeaders.AUTHORIZATION).getValue());
	}

}