package org.vaadin.demo.views.shared.sourcecode;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Turns Java source into HTML highlighted like IntelliJ IDEA; the colors (Vaadin color schemes) live in source-code.css. */
final class JavaSourceHighlighter {

    private JavaSourceHighlighter() {
    }

    /** Marks the interesting line of a file, see {@link #render(String)}. */
    private static final Pattern FOCUS_MARKER = Pattern.compile("\\s*//\\s*focus\\s*$");

    /** Marks a line that is left out completely (e.g. the code that shows the source itself). */
    private static final Pattern HIDE_MARKER = Pattern.compile("//\\s*hide\\s*$");

    private static final Set<String> KEYWORDS = Set.of("abstract", "boolean", "break", "byte", "case", "catch",
            "char", "class", "continue", "default", "do", "double", "else", "enum", "extends", "final", "finally",
            "float", "for", "if", "implements", "import", "instanceof", "int", "interface", "long", "new", "package",
            "private", "protected", "public", "record", "return", "short", "static", "super", "switch", "this",
            "throw", "throws", "try", "var", "void", "while", "true", "false", "null");

    /** Comments, strings, chars, annotations, numbers and words, in that order of precedence. */
    private static final Pattern TOKEN = Pattern.compile(
            "(?<comment>//[^\\n]*|/\\*[\\s\\S]*?\\*/)"
                    + "|(?<string>\"\"\"[\\s\\S]*?\"\"\"|\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*')"
                    + "|(?<annotation>@\\w+)"
                    + "|(?<number>\\b\\d[\\d_]*(?:\\.\\d+)?[lLfFdD]?\\b)"
                    + "|(?<word>\\b[A-Za-z_]\\w*\\b)");

    /** Field declarations such as {@code private TextField name;}, so their uses can be colored like in the IDE. */
    private static final Pattern FIELD = Pattern.compile(
            "^\\s+(?:private|protected|public)\\s+(?:static\\s+)?(?:final\\s+)?[\\w<>,\\s?]+\\s+(\\w+)\\s*[;=]",
            Pattern.MULTILINE);

    /** A method or constructor name in its declaration, e.g. {@code public HelloWorldView(}. */
    private static final Pattern DECLARATION = Pattern.compile(
            "(?:public|protected|private|static|void|>|\\w)\\s+$");

    /** The source of the class, read from {@code src/main/java} (dev mode, run from the project directory). */
    static String readSource(Class<?> viewClass) {
        String relativePath = viewClass.getName().replace('.', '/') + ".java";
        try (InputStream in = viewClass.getResourceAsStream("/sources/" + relativePath)) {
            if (in != null) {
                return new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
            return Files.readString(Path.of("src/main/java", relativePath));
        } catch (IOException e) {
            return "// Source not available: " + relativePath;
        }
    }

    /**
     * The source as highlighted HTML with line numbers; package and imports are left out, as are lines
     * ending in "// hide". The line numbers are those of the file (counted on without hidden lines).
     */
    static String render(String source) {
        // Skip package, imports and the blank lines between them; keep the IDE's line numbers.
        var lines = source.stripTrailing().lines().toList();
        int first = 0;
        while (first < lines.size() && lines.get(first).matches("\\s*(package .*|import .*)?")) {
            first++;
        }
        var shown = new ArrayList<String>();
        for (var line : lines.subList(first, lines.size())) {
            if (!HIDE_MARKER.matcher(line).find()) {
                shown.add(line);
            }
        }

        // A trailing "// focus" marks the line the panel jumps to; the marker itself is not shown.
        int focus = -1;
        for (int i = 0; i < shown.size(); i++) {
            var line = FOCUS_MARKER.matcher(shown.get(i));
            if (line.find()) {
                shown.set(i, line.replaceFirst(""));
                focus = focus < 0 ? i : focus;
            }
        }

        String code = highlight(String.join("\n", shown));
        if (focus >= 0) {
            code = insertAtLine(code, focus, "<span class=\"source-focus-anchor\"></span>");
        }
        var lineNumbers = new ArrayList<String>();
        for (int i = 0; i < shown.size(); i++) {
            int number = first + i + 1;
            lineNumbers.add(i == focus
                    ? "<span class=\"source-focus-line\">" + number + "</span>" : Integer.toString(number));
        }
        return "<div class=\"source-code\"><pre class=\"source-code__gutter\">" + String.join("\n", lineNumbers)
                + "</pre><pre class=\"source-code__code\">" + code + "</pre></div>";
    }

    /** Inserts the markup at the start of the given line (0-based) of the highlighted code. */
    private static String insertAtLine(String code, int line, String markup) {
        int index = 0;
        for (int i = 0; i < line; i++) {
            index = code.indexOf('\n', index) + 1;
        }
        return code.substring(0, index) + markup + code.substring(index);
    }

    private static String highlight(String source) {
        Set<String> fields = FIELD.matcher(source).results().map(m -> m.group(1)).collect(Collectors.toSet());
        var html = new StringBuilder();
        var matcher = TOKEN.matcher(source);
        int last = 0;
        while (matcher.find()) {
            html.append(escape(source.substring(last, matcher.start())));
            html.append(token(matcher, source, fields));
            last = matcher.end();
        }
        return html.append(escape(source.substring(last))).toString();
    }

    private static String token(Matcher matcher, String source, Set<String> fields) {
        String text = matcher.group();
        String type;
        if (matcher.group("comment") != null) {
            type = "comment";
        } else if (matcher.group("string") != null) {
            type = "string";
        } else if (matcher.group("annotation") != null) {
            type = "annotation";
        } else if (matcher.group("number") != null) {
            type = "number";
        } else if (KEYWORDS.contains(text)) {
            type = "keyword";
        } else if (text.matches("[A-Z][A-Z0-9_]+") && matcher.start() > 0 && source.charAt(matcher.start() - 1) == '.') {
            type = "constant";
        } else if (fields.contains(text) && !source.startsWith("(", matcher.end())) {
            type = "field";
        } else if (source.startsWith("(", matcher.end()) && isDeclaration(source, matcher.start())) {
            type = "declaration";
        } else if (source.startsWith("(", matcher.end()) && Character.isLowerCase(text.charAt(0))) {
            type = "call";
        } else if (Character.isUpperCase(text.charAt(0))) {
            type = "class";
        } else {
            return escape(text);
        }
        return "<span class=\"tok-" + type + "\">" + escape(text) + "</span>";
    }

    private static boolean isDeclaration(String source, int start) {
        int lineStart = source.lastIndexOf('\n', start - 1) + 1;
        String before = source.substring(lineStart, start);
        return before.isBlank() ? false
                : before.strip().matches("(?:(?:public|protected|private|static|final|abstract)\\s+)*[\\w<>\\[\\],?\\s]*")
                && DECLARATION.matcher(before).find() && !before.contains("=") && !before.contains("return");
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
