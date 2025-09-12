package io.github.amarchenkov.containerregistry.name;

public class Tag implements Reference {
	@Override
	public Repository getContext() {
		return null;
	}

	@Override
	public String getIdentifier() {
		return "";
	}

	@Override
	public String getName() {
		return "";
	}

	@Override
	public String getScope(String scope) {
		return "";
	}
}
