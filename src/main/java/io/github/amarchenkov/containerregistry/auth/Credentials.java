package io.github.amarchenkov.containerregistry.auth;

/**
 * Basic interface for different type of credential providers.
 */
public interface Credentials {

	/**
	 * @return Authentication info object that can be used for access to Container registry.
	 */
	AuthInfo getAuthenticationInfo();

}
