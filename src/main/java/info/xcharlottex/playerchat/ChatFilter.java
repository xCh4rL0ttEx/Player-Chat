package info.xcharlottex.playerchat;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Bad words, shouting and repeated messages. No Bukkit in here, so it can be tested. */
final class ChatFilter {

    private final List<Pattern> words;
    private final String replacement;
    private final int capsPercent;
    private final int capsMinLength;

    ChatFilter(List<String> blocked, String replacement, int capsPercent, int capsMinLength) {
        this.words = blocked.stream()
                .filter(w -> !w.isBlank())
                .map(w -> Pattern.compile("(?i)\\b" + Pattern.quote(w.trim()) + "\\b"))
                .toList();
        this.replacement = replacement;
        this.capsPercent = capsPercent;
        this.capsMinLength = capsMinLength;
    }

    /** Swaps blocked words for the replacement, one character for each letter. */
    String censor(String message) {
        String out = message;
        for (Pattern word : words) {
            Matcher m = word.matcher(out);
            StringBuilder sb = new StringBuilder();
            while (m.find()) m.appendReplacement(sb, Matcher.quoteReplacement(replacement.repeat(m.group().length())));
            m.appendTail(sb);
            out = sb.toString();
        }
        return out;
    }

    /** Lower-cases a message that's mostly capitals. */
    String calm(String message) {
        if (capsPercent <= 0 || capsPercent >= 100) return message;
        int letters = 0;
        int caps = 0;
        for (char c : message.toCharArray()) {
            if (Character.isLetter(c)) {
                letters++;
                if (Character.isUpperCase(c)) caps++;
            }
        }
        if (letters < capsMinLength || caps * 100 < letters * capsPercent) return message;
        String lower = message.toLowerCase(Locale.ROOT);
        return lower.isEmpty() ? lower : Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    /** Two messages count as the same if they only differ in case, spaces and punctuation. */
    static boolean same(String a, String b) {
        return a != null && b != null && !normal(a).isEmpty() && normal(a).equals(normal(b));
    }

    private static String normal(String s) {
        return s.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]", "");
    }
}
