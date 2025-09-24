package io.github.amarchenkov.containerregistry.auth;

import lombok.RequiredArgsConstructor;

/**
 * Access token credentials data
 */
@RequiredArgsConstructor
public class BearerCredentials implements Credentials {

	private final String token;

	@Override
	public AuthInfo getAuthenticationInfo() {
		return new AuthInfo(token);
	}

}
