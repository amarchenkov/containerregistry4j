package io.github.amarchenkov.containerregistry.auth;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.core5.http.HttpRequest;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

/**
 * Basic interface for different type of credential providers.
 */
public interface AuthStrategy {

	/**
	 * Configures HTTP request in accordance with auth data
	 *
	 * @param request    HTTP request
	 */
	void apply(@NotNull HttpRequest request);

	@Contract("null -> new")
	static @NotNull AuthStrategy of(AuthInfo authInfo) {
		if (authInfo != null) {
			if (!StringUtils.isBlank(authInfo.getUsername()) && !StringUtils.isBlank(authInfo.getPassword())) {
				return new BasicAuthStrategy(authInfo.getUsername(), authInfo.getPassword());
			}
			if (!StringUtils.isBlank(authInfo.getRegistryToken())) {
				return new TokenAuthStrategy(authInfo.getRegistryToken());
			}
		}
		return new NoAuthStrategy();
	}

}
