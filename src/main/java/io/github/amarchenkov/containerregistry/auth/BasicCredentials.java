package io.github.amarchenkov.containerregistry.auth;

import lombok.RequiredArgsConstructor;

/**
 * Login/password credentials data
 */
@RequiredArgsConstructor
public class BasicCredentials implements Credentials {

	private final String username;

	private final String password;

	@Override
	public AuthInfo getAuthenticationInfo() {
		return new AuthInfo(username, password);
	}

}
