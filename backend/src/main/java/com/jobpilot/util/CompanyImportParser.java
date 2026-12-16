package com.jobpilot.util;

import com.jobpilot.enums.AtsType;
import com.jobpilot.verification.VerificationPolicy;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Turns pasted text into company rows for the admin bulk import. It only PARSES: it never contacts any website.
 *
 * <p>One company per line. Fields are separated by commas (name and careers domain are optional):
 * <pre>
 *   greenhouse:stripe
 *   lever:spotify, Spotify
 *   ashby:ramp, Ramp, ramp.com
 *   https://boards.greenhouse.io/cloudflare        (a public board URL also works)
 * </pre>
 * Blank lines and lines starting with # are ignored.
 */
public final class CompanyImportParser {
    public static final int MAX_LINES = 200;

    private static final Pattern TOKEN = Pattern.compile("[A-Za-z0-9._-]{1,100}");
    private static final Pattern DOMAIN = Pattern.compile("[a-z0-9]([a-z0-9-]*[a-z0-9])?(\\.[a-z0-9]([a-z0-9-]*[a-z0-9])?)+");

    private CompanyImportParser() {}

    /** One input line. When {@code error} is null the row is valid and the other fields are filled in. */
    public record Row(int lineNumber, String input, AtsType atsType, String token, String name, String careersDomain,
                      String error) {
        public boolean valid() {
            return error == null;
        }
    }

    public static List<Row> parse(String text) {
        List<Row> rows = new ArrayList<>();
        if (text == null) return rows;
        String[] lines = text.split("\\R", -1);
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            rows.add(parseLine(i + 1, line));
        }
        return rows;
    }

    static Row parseLine(int number, String line) {
        String[] parts = line.split(",", -1);
        if (parts.length > 3) return bad(number, line, "Too many fields. Use: ats:token, Company name, careers domain");
        String first = parts[0].trim();

        AtsType ats;
        String token;
        if (first.regionMatches(true, 0, "http://", 0, 7) || first.regionMatches(true, 0, "https://", 0, 8)) {
            String[] fromUrl = fromBoardUrl(first);
            if (fromUrl == null) {
                return bad(number, line, "Not a Greenhouse, Lever or Ashby board URL");
            }
            ats = AtsType.valueOf(fromUrl[0]);
            token = fromUrl[1];
            if (token.isEmpty()) return bad(number, line, "The URL has no board name in it");
        } else {
            int colon = first.indexOf(':');
            if (colon < 0) return bad(number, line, "Start with greenhouse:, lever: or ashby: followed by the board token");
            String atsText = first.substring(0, colon).trim().toLowerCase(Locale.ROOT);
            token = first.substring(colon + 1).trim();
            ats = switch (atsText) {
                case "greenhouse" -> AtsType.GREENHOUSE;
                case "lever" -> AtsType.LEVER;
                case "ashby" -> AtsType.ASHBY;
                default -> null;
            };
            if (ats == null) return bad(number, line, "Unknown system \"" + atsText + "\". Use greenhouse, lever or ashby");
        }
        if (!TOKEN.matcher(token).matches()) {
            return bad(number, line, "Board token may only contain letters, digits, dot, dash and underscore");
        }

        String name = parts.length > 1 ? parts[1].trim() : "";
        if (name.isEmpty()) name = defaultName(token);
        if (name.length() > 200) return bad(number, line, "Company name is too long");

        String domain = parts.length > 2 ? VerificationPolicy.normalizeDomain(parts[2]) : "";
        if (!domain.isEmpty() && (domain.length() > 255 || !DOMAIN.matcher(domain).matches())) {
            return bad(number, line, "\"" + parts[2].trim() + "\" is not a valid careers domain");
        }
        return new Row(number, line, ats, token, name, domain.isEmpty() ? null : domain, null);
    }

    /** Returns {atsTypeName, token} for a known public board URL, otherwise null. */
    private static String[] fromBoardUrl(String url) {
        URI uri;
        try {
            uri = URI.create(url);
        } catch (IllegalArgumentException e) {
            return null;
        }
        String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
        String atsName;
        if (host.equals("greenhouse.io") || host.endsWith(".greenhouse.io")) atsName = "GREENHOUSE";
        else if (host.equals("lever.co") || host.endsWith(".lever.co")) atsName = "LEVER";
        else if (host.equals("ashbyhq.com") || host.endsWith(".ashbyhq.com")) atsName = "ASHBY";
        else return null;
        String path = uri.getPath() == null ? "" : uri.getPath();
        String token = "";
        for (String seg : path.split("/")) {
            if (!seg.isEmpty()) {
                token = seg;
                break;
            }
        }
        return new String[]{atsName, token};
    }

    /** "my-company_name" becomes "My Company Name". */
    static String defaultName(String token) {
        StringBuilder sb = new StringBuilder();
        for (String w : token.split("[-_.]+")) {
            if (w.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1));
        }
        return sb.length() == 0 ? token : sb.toString();
    }

    private static Row bad(int number, String line, String error) {
        return new Row(number, line, null, null, null, null, error);
    }
}
