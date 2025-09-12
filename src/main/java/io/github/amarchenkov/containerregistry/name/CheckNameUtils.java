package io.github.amarchenkov.containerregistry.name;

import io.github.amarchenkov.containerregistry.exceptions.BadNameException;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;

import java.text.MessageFormat;
import java.util.HashSet;
import java.util.Set;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CheckNameUtils {

	/**
	 * @param element      String to check
	 * @param allowedChars String that contains allowed chars
	 * @param minChar      Minimum amount of chars
	 * @param maxChar      Maximum amount of chars
	 * @throws BadNameException If checks did not pass
	 */
	public static void checkStringElement(@NotNull String element, @NotNull String allowedChars, int minChar, int maxChar) throws BadNameException {
		int charsCount = StringUtils.length(element);
		if (charsCount < minChar || charsCount > maxChar) {
			throw new BadNameException(MessageFormat.format("Must be between {0} and {1} chars in length: {2}", minChar, maxChar, element));
		} else if (!hasOnlyAllowedChars(allowedChars, element)) {
			throw new BadNameException(MessageFormat.format("Can only contain the chars: {0}", allowedChars));
		}
	}

	private static boolean hasOnlyAllowedChars(@NotNull String allowedChars, @NotNull String element) {
		final Set<Character> allowedCharsSet = new HashSet<>();
		for (char c : allowedChars.toCharArray()) {
			allowedCharsSet.add(c);
		}
		for (char c : element.toCharArray()) {
			if (!allowedCharsSet.contains(c)) {
				return false;
			}
		}
		return true;
	}

}
