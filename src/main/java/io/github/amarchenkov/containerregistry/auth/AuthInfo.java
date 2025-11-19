package io.github.amarchenkov.containerregistry.auth;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

/**
 * Authentication information for connecting to Container Registry
 * {@see https://github.com/docker/cli/blob/master/cli/config/types/authconfig.go}
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PACKAGE)
public class AuthInfo {

	public static final String DEFAULT_REGISTRY_ADDRESS = "https://index.docker.io/v1/";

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

	private String registryAddress = DEFAULT_REGISTRY_ADDRESS;

	private String registryToken;

	public static @NotNull AuthInfo basic(String username, String password) {
		return new AuthInfo(username, password);
	}

	public static @NotNull AuthInfo bearer(String token) {
		return new AuthInfo(token);
	}

	public static @NotNull AuthInfo anonymouse() {
		return new AuthInfo();
	}

}
