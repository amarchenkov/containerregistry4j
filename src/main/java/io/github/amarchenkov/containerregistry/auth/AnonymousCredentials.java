package io.github.amarchenkov.containerregistry.auth;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Anonymous acces auth data.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class AnonymousCredentials implements Credentials {

	/**
	 * Singleton implementation of anonymous credentials.
	 */
	public static final Credentials DEFAULT = new AnonymousCredentials();

	@Override
	public AuthInfo getAuthenticationInfo() {
		return new AuthInfo();
	}

}
