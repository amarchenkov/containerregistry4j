package io.github.amarchenkov.containerregistry.auth;

import lombok.RequiredArgsConstructor;
import org.apache.hc.core5.http.HttpHeaders;
import org.apache.hc.core5.http.HttpRequest;
import org.apache.hc.core5.http.message.BasicHeader;
import org.jetbrains.annotations.NotNull;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Login/password credentials data
 */
@RequiredArgsConstructor
public class BasicAuthStrategy implements AuthStrategy {

	private final String username;

	private final String password;

	@Override
	public void apply(@NotNull HttpRequest request) {
		final String usernamePasswordPair = username + ":" + password;
		final String encoded = Base64.getEncoder().encodeToString(usernamePasswordPair.getBytes(StandardCharsets.UTF_8));
		final var auth = new BasicHeader(HttpHeaders.AUTHORIZATION, "Basic " + encoded);

		request.addHeader(auth);
	}

}
