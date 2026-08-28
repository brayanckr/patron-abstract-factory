package com.medicalai.ai;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A minimal, dependency-free recursive-descent JSON parser.
 *
 * This project intentionally avoids third-party JSON libraries so that the
 * whole application can be compiled with nothing but the standard JDK
 * (no Maven/Gradle dependency resolution required). It supports objects,
 * arrays, strings, numbers, booleans and null, which is everything needed
 * to read the responses returned by the Groq chat completions endpoint.
 */
public final class JsonParser {

    private final String source;
    private int position;

    private JsonParser(String source) {
        this.source = source;
        this.position = 0;
    }

    /**
     * Parses a JSON document and returns its root value as one of:
     * {@code Map<String,Object>}, {@code List<Object>}, {@code String},
     * {@code Double}, {@code Boolean} or {@code null}.
     */
    public static Object parse(String json) {
        JsonParser parser = new JsonParser(json);
        parser.skipWhitespace();
        Object value = parser.parseValue();
        parser.skipWhitespace();
        return value;
    }

    private Object parseValue() {
        skipWhitespace();
        char c = peek();
        switch (c) {
            case '{': return parseObject();
            case '[': return parseArray();
            case '"': return parseString();
            case 't':
            case 'f': return parseBoolean();
            case 'n': return parseNull();
            default: return parseNumber();
        }
    }

    private Map<String, Object> parseObject() {
        Map<String, Object> result = new LinkedHashMap<>();
        expect('{');
        skipWhitespace();
        if (peek() == '}') {
            position++;
            return result;
        }
        while (true) {
            skipWhitespace();
            String key = parseString();
            skipWhitespace();
            expect(':');
            Object value = parseValue();
            result.put(key, value);
            skipWhitespace();
            char c = source.charAt(position);
            if (c == ',') {
                position++;
            } else if (c == '}') {
                position++;
                break;
            } else {
                throw new IllegalArgumentException("Malformed JSON object at position " + position);
            }
        }
        return result;
    }

    private List<Object> parseArray() {
        List<Object> result = new ArrayList<>();
        expect('[');
        skipWhitespace();
        if (peek() == ']') {
            position++;
            return result;
        }
        while (true) {
            Object value = parseValue();
            result.add(value);
            skipWhitespace();
            char c = source.charAt(position);
            if (c == ',') {
                position++;
            } else if (c == ']') {
                position++;
                break;
            } else {
                throw new IllegalArgumentException("Malformed JSON array at position " + position);
            }
        }
        return result;
    }

    private String parseString() {
        expect('"');
        StringBuilder sb = new StringBuilder();
        while (true) {
            char c = source.charAt(position++);
            if (c == '"') {
                break;
            }
            if (c == '\\') {
                char next = source.charAt(position++);
                switch (next) {
                    case '"': sb.append('"'); break;
                    case '\\': sb.append('\\'); break;
                    case '/': sb.append('/'); break;
                    case 'b': sb.append('\b'); break;
                    case 'f': sb.append('\f'); break;
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    case 'u':
                        String hex = source.substring(position, position + 4);
                        sb.append((char) Integer.parseInt(hex, 16));
                        position += 4;
                        break;
                    default:
                        throw new IllegalArgumentException("Invalid escape sequence at position " + position);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private Boolean parseBoolean() {
        if (source.startsWith("true", position)) {
            position += 4;
            return Boolean.TRUE;
        }
        if (source.startsWith("false", position)) {
            position += 5;
            return Boolean.FALSE;
        }
        throw new IllegalArgumentException("Invalid literal at position " + position);
    }

    private Object parseNull() {
        if (source.startsWith("null", position)) {
            position += 4;
            return null;
        }
        throw new IllegalArgumentException("Invalid literal at position " + position);
    }

    private Double parseNumber() {
        int start = position;
        while (position < source.length() && "-+.eE0123456789".indexOf(source.charAt(position)) >= 0) {
            position++;
        }
        return Double.parseDouble(source.substring(start, position));
    }

    private void skipWhitespace() {
        while (position < source.length() && Character.isWhitespace(source.charAt(position))) {
            position++;
        }
    }

    private char peek() {
        return source.charAt(position);
    }

    private void expect(char c) {
        skipWhitespace();
        if (source.charAt(position) != c) {
            throw new IllegalArgumentException("Expected '" + c + "' at position " + position);
        }
        position++;
    }

    /**
     * Escapes a string so it can be safely embedded inside a JSON string
     * literal (used when building request bodies).
     */
    public static String escape(String text) {
        if (text == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }
}
