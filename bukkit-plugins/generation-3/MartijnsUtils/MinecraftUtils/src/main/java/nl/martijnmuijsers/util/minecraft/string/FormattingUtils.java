package nl.martijnmuijsers.util.minecraft.string;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import nl.martijnmuijsers.util.collection.Pair;

@UtilityClass
public class FormattingUtils {

	public final char definitionCharacter = '%';
	public final String preOpenTag = "<pre>";
	public final String preCloseTag = "</pre>";

	public final MiniMessage miniMessageParser = MiniMessage.builder().postProcessor(FormattingUtils::resolvePlaceholder).build();

	/**
	 * @deprecated Because it doesn't work well and is actually annoying to write, should find another way in most cases
	 */
	@Deprecated
	public Component resolvePlaceholder(Component placeholder) {
        if (placeholder instanceof TextComponent textComponent && textComponent.content().equals("newline")) {
			return Component.newline();
		}
		return placeholder;
	}

	/**
	 * @deprecated Because it doesn't work well and is actually annoying to write, should find another way in most cases
	 */
	@Deprecated
	public String replaceOrderedDefinitionsWithoutRegardsToPre(String string, String... definitions) {

		if (string.indexOf('%') == -1) {
			return string;
		}

		StringBuilder builder = new StringBuilder("");

		int index = 0;
		overString: while (index < string.length()) {

			int definitionCharacterIndex = string.indexOf(definitionCharacter, index);

			if (definitionCharacterIndex == -1) {
				builder.append(string.substring(index));
				break;
			}

			if (definitionCharacterIndex > index) {
				builder.append(string.substring(index, definitionCharacterIndex));
			}

			index = definitionCharacterIndex + 1;

			for (int definitionI = 0; definitionI < definitions.length - 1; definitionI += 2) {
				if (definitions[definitionI].length() > 0) {
					if (index + definitions[definitionI].length() <= string.length()) {
						if (string.substring(index, index + definitions[definitionI].length()).equals(definitions[definitionI])) {
							builder.append(definitions[definitionI + 1]);
							index += definitions[definitionI].length();
							continue overString;
						}
					}
				}
			}

			builder.append(definitionCharacter);

		}

		return builder.toString();

	}

	/**
	 * @deprecated Because it doesn't work well and is actually annoying to write, should find another way in most cases
	 */
	@Deprecated
	public String[] replaceOrderedDefinitionsWithoutRegardsToPreForAll(String[] strings, String... definitions) {
		String[] results = new String[strings.length];
		for (int i = 0; i < strings.length; i++) {
			results[i] = replaceOrderedDefinitionsWithoutRegardsToPre(strings[i], definitions);
		}
		return results;
	}

	/**
	 * @deprecated Because it doesn't work well and is actually annoying to write, should find another way in most cases
	 */
	@Deprecated
	public String[] orderDefinitions(String... definitions) {
		boolean isMisOrdered = false;
		for (int i = 2; i < definitions.length - 1; i += 2) {
			if (definitions[i].length() > definitions[i-2].length()) {
				isMisOrdered = true;
				break;
			}
		}
		if (!isMisOrdered) {
			return definitions;
		}
		List<Pair<String, String>> definitionList = new ArrayList<>();
		for (int i = 0; i < definitions.length - 1; i += 2) {
			definitionList.add(new Pair<>(definitions[i], definitions[i + 1]));
		}
		Collections.sort(definitionList, (definition1, definition2) -> -Integer.compare(definition1.first().length(), definition2.first().length()));
		String[] orderedDefinitions = new String[definitionList.size() * 2];
		for (int i = 0; i < definitionList.size(); i++) {
			orderedDefinitions[i * 2] = definitionList.get(i).first();
			orderedDefinitions[i * 2 + 1] = definitionList.get(i).second();
		}
		return orderedDefinitions;
	}

	/**
	 * @deprecated Because it doesn't work well and is actually annoying to write, should find another way in most cases
	 */
	@Deprecated
	public String replaceDefinitions(String string, String... definitions) {
		return replaceOrderedDefinitions(string, orderDefinitions(definitions));
	}

	/**
	 * @deprecated Because it doesn't work well and is actually annoying to write, should find another way in most cases
	 */
	@Deprecated
	public String replaceOrderedDefinitions(String string, String... definitions) {

		StringBuilder builder = new StringBuilder("");

		int preDepth = 0;

		int index = 0;
		while (index < string.length()) {

			int nextPreOpenIndex = string.indexOf(preOpenTag, index);
			int nextPreCloseIndex = string.indexOf(preCloseTag, index);
			if (preDepth == 0) {
				nextPreCloseIndex = -1;
			}

			if (nextPreOpenIndex != -1 && (nextPreOpenIndex < nextPreCloseIndex || nextPreCloseIndex == -1)) {

				int startOfInsidePreIndex = nextPreOpenIndex + preOpenTag.length();
				if (preDepth == 0) {
					builder.append(replaceOrderedDefinitionsWithoutRegardsToPre(string.substring(index, startOfInsidePreIndex), definitions));
				} else {
					builder.append(string.substring(index, startOfInsidePreIndex));
				}
				index = startOfInsidePreIndex;
				preDepth += 1;

			} else if (nextPreCloseIndex != -1 && (nextPreCloseIndex < nextPreOpenIndex || nextPreOpenIndex == -1)) {

				int startOfOutsidePreIndex = nextPreCloseIndex + preCloseTag.length();
				builder.append(string.substring(index, startOfOutsidePreIndex));
				index = startOfOutsidePreIndex;
				preDepth -= 1;

			} else {

				if (preDepth == 0) {
					builder.append(replaceOrderedDefinitionsWithoutRegardsToPre(string.substring(index), definitions));
				} else {
					builder.append(string.substring(index));
				}

				break;

			}

		}

		return builder.toString();

	}

	/**
	 * @deprecated Because it doesn't work well and is actually annoying to write, should find another way in most cases
	 */
	@Deprecated
	public String[] replaceDefinitionsForAll(String[] strings, String... definitions) {
		String[] results = new String[strings.length];
		for (int i = 0; i < strings.length; i++) {
			results[i] = replaceDefinitions(strings[i], definitions);
		}
		return results;
	}

	/**
	 * @deprecated Because it doesn't work well and is actually annoying to write, should find another way in most cases
	 */
	@Deprecated
	public Component formatMiniMessageWithDefinitions(String string, String... definitions) {
		return miniMessageParser.deserialize(replaceDefinitions(string, definitions));
	}

	/**
	 * @deprecated Because it doesn't work well and is actually annoying to write, should find another way in most cases
	 */
	@Deprecated
	public Component[] formatMiniMessageWithDefinitionsForAll(String[] strings, String... definitions) {
		Component[] results = new Component[strings.length];
		for (int i = 0; i < strings.length; i++) {
			results[i] = formatMiniMessageWithDefinitions(strings[i], definitions);
		}
		return results;
	}

}
