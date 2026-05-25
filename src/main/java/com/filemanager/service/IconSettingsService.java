package com.filemanager.service;

import com.filemanager.model.IconRule;

import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class IconSettingsService {

    private static final String PRESET_RULES = "/com/filemanager/config/icon-rules.json";
    private static final String IMAGE_FOLDER = "/com/filemanager/images/";
    private static final Pattern JSON_OBJECT_PATTERN = Pattern.compile("\\{([^{}]*)}");
    private static final Pattern JSON_FIELD_PATTERN = Pattern.compile("\"([^\"]+)\"\\s*:\\s*\"((?:\\\\\"|[^\"])*)\"");

    private final Path userRulesPath = Path.of(System.getProperty("user.home"), ".file-manager-icon-rules.json");
    private final List<IconRule> rules = new ArrayList<>();

    public IconSettingsService() {
        reload();
    }

    public void reload() {
        rules.clear();
        rules.addAll(loadPresetRules());
        rules.addAll(loadUserRules());
    }

    public List<IconRule> getRules() {
        return new ArrayList<>(rules);
    }

    public List<String> getAvailableIcons() {
        List<String> icons = new ArrayList<>();

        try {
            URL imageUrl = IconSettingsService.class.getResource(IMAGE_FOLDER);
            if (imageUrl == null) {
                return icons;
            }

            Path imageDirectory = Path.of(imageUrl.toURI());
            try (var stream = Files.list(imageDirectory)) {
                stream.filter(path -> path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".svg"))
                        .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                        .forEach(path -> icons.add(IMAGE_FOLDER + path.getFileName()));
            }
        } catch (Exception ignored) {
            // The settings screen can still work with manually entered paths.
        }

        return icons;
    }

    public void addUserRule(String kind, String pattern, String icon) throws IOException {
        IconRule rule = new IconRule(normalize(kind), normalize(pattern), icon, "user");
        rules.add(rule);
        saveUserRules();
    }

    public String resolveIcon(Path path, boolean directory) {
        String fileName = path.getFileName() == null ? path.toString() : path.getFileName().toString();
        String normalizedName = normalize(fileName);

        if (normalizedName.contains("tailwind")) {
            return findFirstIcon("name-contains", "tailwind", "/com/filemanager/images/tailwind-svgrepo-com.svg");
        }

        if (directory) {
            return findFirstIcon("folder", "*", "/com/filemanager/images/folder-2-svgrepo-com.svg");
        }

        for (int index = rules.size() - 1; index >= 0; index--) {
            IconRule rule = rules.get(index);
            if ("name".equals(rule.getKind()) && normalizedName.equals(normalize(rule.getPattern()))) {
                return rule.getIcon();
            }
        }

        for (int index = rules.size() - 1; index >= 0; index--) {
            IconRule rule = rules.get(index);
            if ("name-contains".equals(rule.getKind()) && normalizedName.contains(normalize(rule.getPattern()))) {
                return rule.getIcon();
            }
        }

        String extension = extensionOf(normalizedName);
        for (int index = rules.size() - 1; index >= 0; index--) {
            IconRule rule = rules.get(index);
            if ("extension".equals(rule.getKind()) && extension.equals(normalize(rule.getPattern()))) {
                return rule.getIcon();
            }
        }

        return "/com/filemanager/images/script-svgrepo-com.svg";
    }

    private List<IconRule> loadPresetRules() {
        try (var input = IconSettingsService.class.getResourceAsStream(PRESET_RULES)) {
            if (input == null) {
                return List.of();
            }

            String json = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            return parseRules(json);
        } catch (Exception ignored) {
            return List.of();
        }
    }

    private List<IconRule> loadUserRules() {
        if (!Files.exists(userRulesPath)) {
            return List.of();
        }

        try {
            return parseRules(Files.readString(userRulesPath, StandardCharsets.UTF_8));
        } catch (Exception ignored) {
            return List.of();
        }
    }

    private void saveUserRules() throws IOException {
        List<IconRule> userRules = rules.stream()
                .filter(rule -> "user".equals(rule.getSource()))
                .toList();

        Files.writeString(userRulesPath, toJson(userRules), StandardCharsets.UTF_8);
    }

    private List<IconRule> parseRules(String json) {
        List<IconRule> parsedRules = new ArrayList<>();
        Matcher objectMatcher = JSON_OBJECT_PATTERN.matcher(json);

        while (objectMatcher.find()) {
            String body = objectMatcher.group(1);
            String kind = "";
            String pattern = "";
            String icon = "";
            String source = "";

            Matcher fieldMatcher = JSON_FIELD_PATTERN.matcher(body);
            while (fieldMatcher.find()) {
                String key = fieldMatcher.group(1);
                String value = unescape(fieldMatcher.group(2));

                switch (key) {
                    case "kind" -> kind = value;
                    case "pattern" -> pattern = value;
                    case "icon" -> icon = value;
                    case "source" -> source = value;
                    default -> {
                    }
                }
            }

            if (!kind.isBlank() && !pattern.isBlank() && !icon.isBlank()) {
                parsedRules.add(new IconRule(kind, pattern, icon, source.isBlank() ? "preset" : source));
            }
        }

        return parsedRules;
    }

    private String toJson(List<IconRule> userRules) {
        StringBuilder json = new StringBuilder();
        json.append("[\n");

        for (int index = 0; index < userRules.size(); index++) {
            IconRule rule = userRules.get(index);
            json.append("  {\n");
            json.append("    \"kind\": \"").append(escape(rule.getKind())).append("\",\n");
            json.append("    \"pattern\": \"").append(escape(rule.getPattern())).append("\",\n");
            json.append("    \"icon\": \"").append(escape(rule.getIcon())).append("\",\n");
            json.append("    \"source\": \"user\"\n");
            json.append("  }");

            if (index < userRules.size() - 1) {
                json.append(",");
            }

            json.append("\n");
        }

        json.append("]\n");
        return json.toString();
    }

    private String findFirstIcon(String kind, String pattern, String fallback) {
        return rules.stream()
                .filter(rule -> kind.equals(rule.getKind()) && pattern.equals(normalize(rule.getPattern())))
                .map(IconRule::getIcon)
                .findFirst()
                .orElse(fallback);
    }

    private String extensionOf(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == fileName.length() - 1) {
            return "";
        }

        return fileName.substring(dotIndex + 1);
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private String escape(String value) {
        return value == null ? "" : value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private String unescape(String value) {
        return value == null ? "" : value.replace("\\\"", "\"").replace("\\\\", "\\");
    }
}
