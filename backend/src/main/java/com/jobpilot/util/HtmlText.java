package com.jobpilot.util;

import java.util.regex.Pattern;

/** Turns job-board HTML (sometimes entity-escaped twice) into readable plain text. Never executes or renders HTML. */
public final class HtmlText {
    private static final Pattern BLOCK = Pattern.compile("(?i)</?(p|div|br|li|ul|ol|h[1-6]|tr|section)[^>]*>");
    private static final Pattern TAGS = Pattern.compile("<[^>]+>");

    private HtmlText() {}

    public static String strip(String html) {
        if (html == null || html.isBlank()) return "";
        String s = unescape(unescape(html));
        s = BLOCK.matcher(s).replaceAll("\n");
        s = TAGS.matcher(s).replaceAll("");
        s = unescape(s);
        s = s.replace(' ', ' ').replaceAll("[ \\t]+", " ").replaceAll("\\s*\\n\\s*", "\n").replaceAll("\\n{3,}", "\n\n");
        return s.trim();
    }

    private static String unescape(String s) {
        return s.replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&#39;", "'")
                .replace("&apos;", "'").replace("&nbsp;", " ").replace("&amp;", "&");
    }
}
