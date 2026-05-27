package com.filemanager.build;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TailwindApplyPreprocessor {

    private static final Pattern SIMPLE_CLASS_RULE = Pattern.compile(
            "(?s)\\.([A-Za-z0-9_-]+)\\s*\\{([^{}]*)}"
    );
    private static final Pattern APPLY_PATTERN = Pattern.compile("@apply\\s+([^;]+);");

    public static void main(String[] args) throws IOException {
        Path tailwindPath = args.length > 0 ? Path.of(args[0]) : Path.of("src", "main", "styles", "tailwind-utilities.css");
        Path inputPath = args.length > 1 ? Path.of(args[1]) : Path.of("src", "main", "styles", "style.css");
        Path outputPath = args.length > 2 ? Path.of(args[2]) : Path.of("target", "generated-resources", "com", "filemanager", "styles", "final_style.css");

        TailwindApplyPreprocessor preprocessor = new TailwindApplyPreprocessor();
        preprocessor.process(tailwindPath, inputPath, outputPath);

        System.out.println("Generated CSS: " + outputPath.toAbsolutePath());
    }

    public void process(Path tailwindPath, Path inputPath, Path outputPath) throws IOException {
        String tailwindCss = Files.readString(tailwindPath, StandardCharsets.UTF_8);
        String sourceCss = Files.readString(inputPath, StandardCharsets.UTF_8);

        Map<String, List<String>> utilityDeclarations = parseUtilities(tailwindCss);
        String compiledCss = expandApply(sourceCss, utilityDeclarations);

        Path parent = outputPath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        Files.writeString(outputPath, compiledCss, StandardCharsets.UTF_8);
    }

    private Map<String, List<String>> parseUtilities(String css) {
        Map<String, List<String>> utilities = new HashMap<>();
        Matcher matcher = SIMPLE_CLASS_RULE.matcher(stripComments(css));

        while (matcher.find()) {
            String className = matcher.group(1).trim();
            String body = matcher.group(2).trim();
            List<String> declarations = parseDeclarations(body);

            if (!declarations.isEmpty()) {
                utilities.put(className, declarations);
            }
        }

        return utilities;
    }

    private String expandApply(String css, Map<String, List<String>> utilityDeclarations) {
        StringBuilder result = new StringBuilder();
        Matcher matcher = APPLY_PATTERN.matcher(css);
        int previousEnd = 0;

        while (matcher.find()) {
            result.append(css, previousEnd, matcher.start());
            trimTrailingHorizontalWhitespace(result);

            String[] classNames = matcher.group(1).trim().split("\\s+");
            List<String> declarations = collectDeclarations(classNames, utilityDeclarations);
            String indent = detectIndent(css, matcher.start());

            for (String declaration : declarations) {
                result.append(indent).append(declaration).append(System.lineSeparator());
            }

            previousEnd = skipApplyLineEnd(css, matcher.end());
        }

        result.append(css.substring(previousEnd));
        return result.toString();
    }

    private int skipApplyLineEnd(String css, int position) {
        int index = position;
        int afterLineEnd = position;

        while (index < css.length()) {
            char current = css.charAt(index);

            if (current == ' ' || current == '\t') {
                index++;
                continue;
            }

            if (current == '\r' && index + 1 < css.length() && css.charAt(index + 1) == '\n') {
                afterLineEnd = index + 2;
                break;
            }

            if (current == '\n' || current == '\r') {
                afterLineEnd = index + 1;
                break;
            }

            return position;
        }

        int nextContent = afterLineEnd;
        while (nextContent < css.length()) {
            char current = css.charAt(nextContent);

            if (current == ' ' || current == '\t' || current == '\r' || current == '\n') {
                nextContent++;
                continue;
            }

            return current == '}' ? nextContent : afterLineEnd;
        }

        return afterLineEnd;
    }

    private void trimTrailingHorizontalWhitespace(StringBuilder text) {
        while (!text.isEmpty()) {
            char last = text.charAt(text.length() - 1);

            if (last != ' ' && last != '\t') {
                return;
            }

            text.deleteCharAt(text.length() - 1);
        }
    }

    private List<String> collectDeclarations(String[] classNames, Map<String, List<String>> utilityDeclarations) {
        Map<String, String> merged = new LinkedHashMap<>();
        Set<String> missingClasses = new HashSet<>();
        String[] padding = null;

        for (String rawClassName : classNames) {
            String className = normalizeClassName(rawClassName);

            if (className.isBlank()) {
                continue;
            }

            List<String> declarations = utilityDeclarations.get(className);

            if (declarations == null) {
                missingClasses.add(className);
                continue;
            }

            for (String declaration : declarations) {
                int colonIndex = declaration.indexOf(':');
                String property = colonIndex > -1 ? declaration.substring(0, colonIndex).trim() : declaration;

                if ("-fx-padding".equals(property)) {
                    padding = mergePadding(padding, className, declaration);
                    merged.put(property, formatPadding(padding));
                    continue;
                }

                merged.put(property, declaration);
            }
        }

        if (!missingClasses.isEmpty()) {
            throw new IllegalArgumentException("Unknown Tailwind utility classes: " + String.join(", ", missingClasses));
        }

        return new ArrayList<>(merged.values());
    }

    private String[] mergePadding(String[] current, String className, String declaration) {
        String[] values = parsePaddingValues(declaration);

        if (current == null) {
            current = new String[]{"0", "0", "0", "0"};
        }

        if (className.startsWith("px-")) {
            current[1] = values[1];
            current[3] = values[3];
        } else if (className.startsWith("py-")) {
            current[0] = values[0];
            current[2] = values[2];
        } else if (className.startsWith("pt-")) {
            current[0] = values[0];
        } else if (className.startsWith("pr-")) {
            current[1] = values[1];
        } else if (className.startsWith("pb-")) {
            current[2] = values[2];
        } else if (className.startsWith("pl-")) {
            current[3] = values[3];
        } else {
            current = values;
        }

        return current;
    }

    private String[] parsePaddingValues(String declaration) {
        String value = declaration
                .replace("-fx-padding:", "")
                .replace(";", "")
                .trim();
        String[] parts = value.split("\\s+");

        if (parts.length == 1) {
            return new String[]{parts[0], parts[0], parts[0], parts[0]};
        }

        if (parts.length == 2) {
            return new String[]{parts[0], parts[1], parts[0], parts[1]};
        }

        if (parts.length == 3) {
            return new String[]{parts[0], parts[1], parts[2], parts[1]};
        }

        return new String[]{parts[0], parts[1], parts[2], parts[3]};
    }

    private String formatPadding(String[] padding) {
        return "-fx-padding: " + padding[0] + " " + padding[1] + " " + padding[2] + " " + padding[3] + ";";
    }

    private List<String> parseDeclarations(String body) {
        List<String> declarations = new ArrayList<>();
        String[] parts = body.split(";");

        for (String part : parts) {
            String declaration = part.trim();

            if (!declaration.isEmpty()) {
                declarations.add(declaration + ";");
            }
        }

        return declarations;
    }

    private String normalizeClassName(String className) {
        String normalized = className.trim();
        return normalized.startsWith(".") ? normalized.substring(1) : normalized;
    }

    private String stripComments(String css) {
        return css.replaceAll("(?s)/\\*.*?\\*/", "");
    }

    private String detectIndent(String css, int position) {
        int lineStart = css.lastIndexOf('\n', position);
        int start = lineStart == -1 ? 0 : lineStart + 1;
        StringBuilder indent = new StringBuilder();

        for (int index = start; index < position; index++) {
            char current = css.charAt(index);
            if (current == ' ' || current == '\t') {
                indent.append(current);
            } else {
                break;
            }
        }

        return indent.toString();
    }
}
