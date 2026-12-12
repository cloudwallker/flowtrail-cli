package dev.flowtrail.rag;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/** Identifier/camel-case terms and Chinese bigrams; no network or dictionary download. */
public final class KeywordTokenizer {
  private static final Pattern WORD = Pattern.compile("[\\p{L}\\p{N}_]+");

  private static final Pattern PARTS =
      Pattern.compile("_+|(?<=[a-z0-9])(?=[A-Z])|(?<=[A-Z])(?=[A-Z][a-z])");

  private KeywordTokenizer() {}

  private static boolean isHan(int codePoint) {
    return Character.UnicodeScript.of(codePoint) == Character.UnicodeScript.HAN;
  }

  public static List<String> terms(String text) {
    var result = new LinkedHashSet<String>();
    var matcher = WORD.matcher(text);
    while (matcher.find()) {
      String original = matcher.group();
      result.add(original.toLowerCase(Locale.ROOT));
      int[] chars = original.codePoints().toArray();
      int start = 0;
      for (int end = 1; end <= chars.length; end++) {
        if (end < chars.length && isHan(chars[end - 1]) == isHan(chars[end])) continue;
        String run = new String(chars, start, end - start);
        for (String part : PARTS.split(run)) {
          if (!part.isBlank()) result.add(part.toLowerCase(Locale.ROOT));
        }
        start = end;
      }
      for (int i = 0; i + 1 < chars.length; i++) {
        if (isHan(chars[i]) && isHan(chars[i + 1])) {
          result.add(new String(chars, i, 2));
        }
      }
    }
    return List.copyOf(result);
  }
}
