package io.github.amarchenkov.containerregistry.auth;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Authentication information for connecting to Container Registry
 * {@see https://github.com/docker/cli/blob/master/cli/config/types/authconfig.go}
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PACKAGE)
public class AuthInfo {

	AuthInfo(String username, String password) {
		this.username = username;
		this.password = password;
	}

	AuthInfo(String token) {
		this.registryToken = token;
	}

	private String username;

	private String password;

	private String auth;

	private String identityToken;

	private String registryToken;
}
