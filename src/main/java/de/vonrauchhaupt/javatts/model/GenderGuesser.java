package de.vonrauchhaupt.javatts.model;

import jakarta.validation.constraints.NotNull;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class GenderGuesser {
    private static final Pattern SPECIAL_PATTERN = Pattern.compile("[\u00DF\u00C6\u00E6\u0152\u0153\u00D8\u00F8\u0141\u0142]");
    private static final Pattern DIACRITICS = Pattern.compile("\\p{M}+");
    private static final Map<String, String> SPECIAL_MAPPING = Map.of(
            "\u00DF", "s",
            "\u00C6", "A",
            "\u00E6", "a",
            "\u0153", "o",
            "\u0152", "O",
            "\u00D8", "O",
            "\u00F8", "o",
            "\u0141", "L",
            "\u0142", "l");
    private static final List<String> MALE_NAMES = List.of("augustin", "bilal", "hans", "miles", "micah", "easton", "russel",
            "trevor", "hugh", "edwin", "spencer", "noa", "teddy", "marcos", "ulises", "anton", "mirko", "baptiste", "brooklyn",
            "guillermo", "gustav", "harper", "henrik", "igor", "eirik", "leon", "maarten", "mika", "nico", "oliver", "peter",
            "marcelo", "marius", "matteo", "mattias", "jules", "leonel", "lucien", "mats", "master", "michal", "pawel",
            "reuben", "toby", "otavio");
    private static final List<String> FEMALE_NAMES = List.of("freya", "maeve", "victoria", "pippa", "candela",
            "alba", "alicia", "rebeca", "regina", "jette", "nele", "annika", "lotta", "jule", "josefine", "celia", "clarice",
            "coralie", "débora", "eva", "fairy", "francesca", "guilia", "hanne", "helene", "giulia", "karolina", "lilou",
            "maja", "marta", "isadora", "martina", "natalia", "nerea", "tilly", "zoey", "noemie", "lottie", "svea",
            "eva_k", "kerstin", "ramona", "cori");

    public static String normalize(String name) {
        if (name == null)
            name = "";
        name = name.trim().toLowerCase(Locale.ROOT);
        Matcher matcher = SPECIAL_PATTERN.matcher(name);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            String replacement = SPECIAL_MAPPING.get(matcher.group());
            matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(sb);

        String normalized = Normalizer.normalize(sb.toString(), Normalizer.Form.NFD);
        return DIACRITICS.matcher(normalized).replaceAll("");
    }

    @NotNull
    public static SpeakerGender guess(String name) {
        if (name == null || name.isBlank()) {
            return SpeakerGender.UNKNOWN;
        }
        name = normalize(name);
        if (MALE_NAMES.contains(name))
            return SpeakerGender.MALE;
        if (FEMALE_NAMES.contains(name))
            return SpeakerGender.FEMALE;
        return SpeakerGender.UNKNOWN;
    }
}



