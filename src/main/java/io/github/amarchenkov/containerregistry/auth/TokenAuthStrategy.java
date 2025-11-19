package io.github.amarchenkov.containerregistry.auth;

import io.github.amarchenkov.containerregistry.exceptions.BadCredentialsException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.hc.core5.http.HttpHeaders;
import org.apache.hc.core5.http.HttpRequest;
import org.apache.hc.core5.http.message.BasicHeader;
import org.jetbrains.annotations.NotNull;

/**
 * Access token credentials data
 */
@Slf4j
public class TokenAuthStrategy implements AuthStrategy {

	private final String token;

	public TokenAuthStrategy(String token) {
		if (StringUtils.isBlank(token)) {
			throw new BadCredentialsException("token cannot be blank");
		}
		this.token = token;
	}

	@Override
	public void apply(@NotNull HttpRequest request) {
		if (StringUtils.isBlank(token)) {
			log.warn("Attempt to apply token auth with NULL token to request {}", request);
			return;
		}
		final var auth = new BasicHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token);
		request.addHeader(auth);
	}

}
