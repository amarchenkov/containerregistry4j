package io.github.amarchenkov.containerregistry.auth;

import lombok.extern.slf4j.Slf4j;
import org.apache.hc.core5.http.HttpRequest;
import org.jetbrains.annotations.NotNull;

/**
 * Anonymous access auth strategy.
 */
@Slf4j
public class NoAuthStrategy implements AuthStrategy {

	@Override
	public void apply(@NotNull HttpRequest request) {
		log.debug("NoOp auth strategy applied for request {}", request);
	}

}
