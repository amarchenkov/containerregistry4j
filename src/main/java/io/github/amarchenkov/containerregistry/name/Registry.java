package io.github.amarchenkov.containerregistry.name;

import io.github.amarchenkov.containerregistry.exceptions.BadNameException;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;
import org.apache.commons.net.util.SubnetUtils;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.net.*;
import java.text.MessageFormat;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Docker registry name in a structured form
 */
@Slf4j
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class Registry {

	private static final Pattern LOCALHOST_REG_EX = Pattern.compile(".*\\.local(?:host)?(?::\\d{1,5})?$");

	private static final Pattern LOOPBACK_REG_EX = Pattern.compile("127\\.0\\.0\\.1");

	private static final Pattern LOOPBACK_IP_V6_REGEX = Pattern.compile("::1");

	private static final SubnetUtils[] CIDR = {
			new SubnetUtils("10.0.0.0/8"),
			new SubnetUtils("172.16.0.0/12"),
			new SubnetUtils("192.168.0.0/16")
	};

	@Getter
	private final String registryName;

	private final boolean insecure;

	@Contract("_ -> new")
	public @NotNull Repository addRepository(Set<String> repo) {
		return new Repository(this, String.join("/", repo));
	}

	public @NotNull String getSchema() {
		if (this.insecure || isRFC1918() || Strings.CS.startsWith(registryName, "localhost:")
			|| LOCALHOST_REG_EX.matcher(registryName).find() || LOOPBACK_REG_EX.matcher(registryName).find()
			|| LOOPBACK_IP_V6_REGEX.matcher(registryName).find()) {
			return "http";
		}
		return "https";
	}

	private boolean isRFC1918() {
		String ipStr = StringUtils.split(registryName, ":")[0];

		try {
			InetAddress ip = InetAddress.getByName(ipStr);
			log.debug("IP address: {}", ip);
			if (!Strings.CS.equals(ip.getHostAddress(), ipStr)) {
				log.debug("Got a valid hostname {} but it is not an IP address", ip.getHostName());
				return false;
			}
		} catch (UnknownHostException e) {
			log.info("Invalid IP address - {}", ipStr);
			return false;
		}

		for (SubnetUtils cidr : CIDR) {
			if (cidr.getInfo().isInRange(ipStr)) {
				return true;
			}
		}
		return false;
	}

	@Contract(pure = true)
	public @NotNull String getScope() {
		return "registry:catalog:*";
	}

	@Override
	public String toString() {
		return registryName;
	}

	@Contract("_, _ -> new")
	public static @NotNull Registry of(String name, @NotNull Options options) {
		if (options.isStrict() && StringUtils.isBlank(name)) {
			throw new BadNameException("Strict validation requires the registry to be explicitly defined");
		}

		checkRegistryName(name);

		if (StringUtils.isBlank(name)) {
			name = Options.DEFAULT_REGISTRY;
		}

		if (Options.DEFAULT_REGISTRY_ALIAS.equals(name)) {
			name = Options.DEFAULT_REGISTRY;
		}

		return new Registry(name, options.isInsecure());
	}

	private static void checkRegistryName(String registryName) {
		try {
			final URI uri = URI.create("//" + registryName);
			if (!Strings.CS.contains(uri.getAuthority(), registryName)) {
				throw new BadNameException(MessageFormat.format("Must be valid RFC 3986 URI. Got {0}", uri));
			}
		} catch (IllegalArgumentException e) {
			throw new BadNameException("Must be valid RFC 3986 URI", e);
		}
	}

}
