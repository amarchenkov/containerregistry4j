package io.github.amarchenkov.containerregistry.name;

/**
 * Indicates that object can return scope for a given action
 */
public interface Scoped {

	/**
	 * @param scope Scope for reference
	 * @return scope needed to access this reference
	 */
	String getScope(String scope);

}
