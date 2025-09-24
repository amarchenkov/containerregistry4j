package io.github.amarchenkov.containerregistry.spec.tarball;

import io.github.amarchenkov.containerregistry.core.Hash;
import io.github.amarchenkov.containerregistry.core.Layer;
import io.github.amarchenkov.containerregistry.core.MediaType;

import java.io.InputStream;

/**
 *
 */
class TarballLayer implements Layer, Layer.Reader {

	@Override
	public Hash getDigest() {
		return null;
	}

	@Override
	public Hash getDiffId() {
		return null;
	}

	@Override
	public long getSize() {
		return 0;
	}

	@Override
	public MediaType getMediaType() {
		return null;
	}

	@Override
	public InputStream getCompressed() {
		return null;
	}

	@Override
	public InputStream getUncompressed() {
		return null;
	}

}
