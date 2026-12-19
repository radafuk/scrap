// SPDX-License-Identifier: WTFPL
package helium314.keyboard.nafo;
import java.util.*;

public final class Rules {
    private static final Map<String, String[]> words = new HashMap<>();
    private final Map<String, Integer> last = new HashMap<>();
    private final Random random = new Random();
    private static void add(String locale, String word, String... variants) {
        words.put(locale + "/" + word, variants);
    }
    static {
        add("en", "russia", "russia", "ruzzia", "ruZZia", "ruSSia", "ᵣussia", "Orcistan", "moskalia");
        add("en", "putin", "putin", "putler", "kremlin dwarf", "💩tin", "ₚutin");
        add("en", "trump", "trump");
        add("en", "kremlin", "kremlin", "ₖremlin");
        add("en", "muscovy", "muscovy", "ₘuscovy");
        add("en", "russian", "ruzzian", "ruZZian", "ruSSian", "ᵣussian");
        add("en", "russians", "ruzzians", "ruZZians", "ruSSians", "ᵣussians");
        add("de", "russland", "russland");
        add("hu", "oroszország", "oroszország");
        add("pl", "rosja", "rosja");
        add("uk", "росія", "росія");
        add("fr", "russie", "russie");
        add("es", "rusia", "rusia");
    }
    // Explicit alternative spellings bypass both the random pool and normal autocorrect.
    // Keep deliberate casing. Remove only an initial capital supplied by the IME.
    public String literal(String word, boolean automatic) {
        // Protect the acronym before dictionary correction, in every language.
        if ("nafo".equalsIgnoreCase(word)) {
            return automatic && "Nafo".equals(word) ? "nafo" : word;
        }
        if (word == null || word.length()<6 || word.length()>8) return null;
        switch (word.toLowerCase(Locale.ROOT)) {
            case "ruzzia": case "ruzzian": case "ruzzians":
            case "ᵣussia": case "ᵣussian": case "ᵣussians":
                break;
            case "russia": case "russian": case "russians":
                if (!word.regionMatches(2, "SS", 0, 2)) return null;
                break;
            default: return null;
        }
        if (automatic && word.startsWith("Ru")) return "r" + word.substring(1);
        return word;
    }

    public boolean candidate(String word, boolean automatic, int separator) {
        if (word == null || word.isEmpty() || word.length()>12 ||
            " \n.,!?…".indexOf(separator)<0) return false;
        String lower = word.toLowerCase(Locale.ROOT);
        if (!word.equals(lower) && !(automatic && word.substring(1).equals(lower.substring(1)))) return false;
        for (String id : words.keySet()) if (id.endsWith("/"+lower)) return true;
        return false;
    }
    public String pick(String word, Locale primary, List<Locale> secondary, CharSequence preceding) {
        if (preceding==null || !preceding.toString().endsWith(word)) return null;
        int i = preceding.length()-word.length();
        if (i>0 && !Character.isWhitespace(preceding.charAt(i-1)) &&
                "(\"“‘[«".indexOf(preceding.charAt(i-1))<0) return null;
        String suffix = "/" + word.toLowerCase(Locale.ROOT);
        String id = primary.getLanguage()+suffix;
        if (!words.containsKey(id)) {
            for (Locale l: secondary) {
                id = l.getLanguage()+suffix;
                if (words.containsKey(id)) break;
            }
        }
        String[] pool = words.get(id);
        if (pool==null) return null;
        Integer prev = last.get(id);
        int next = 0;
        if (pool.length>1) {
            next=random.nextInt(pool.length-(prev==null?0:1));
            if (prev!=null && next>=prev) next++;
            last.put(id,next);
        }
        return pool[next];
    }
}
