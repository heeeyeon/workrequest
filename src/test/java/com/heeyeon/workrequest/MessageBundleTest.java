package com.heeyeon.workrequest;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * メッセージファイルのキー漏れを防ぐテスト。
 */
class MessageBundleTest {

    private static final Path RESOURCES = Path.of("src/main/resources");
    private static final Pattern KEY_PATTERN =
            Pattern.compile("[\"{]((?:error|validation)\\.[a-z0-9.-]+)[\"}]");

    @Test
    @DisplayName("messages.propertiesとmessages_ja.propertiesのキーが一致する")
    void bothBundlesHaveSameKeys() throws IOException {
        Set<String> defaultKeys = loadKeys(RESOURCES.resolve("messages.properties"));
        Set<String> japaneseKeys = loadKeys(RESOURCES.resolve("messages_ja.properties"));
        assertEquals(defaultKeys, japaneseKeys);
    }

    @Test
    @DisplayName("コードで使うメッセージキーがすべて定義されている")
    void allUsedKeysAreDefined() throws IOException {
        Set<String> defined = loadKeys(RESOURCES.resolve("messages.properties"));
        Set<String> used = new TreeSet<>();
        try (Stream<Path> files = Files.walk(Path.of("src/main/java"))) {
            for (Path file : files.filter(p -> p.toString().endsWith(".java")).toList()) {
                Matcher matcher = KEY_PATTERN.matcher(Files.readString(file));
                while (matcher.find()) {
                    used.add(matcher.group(1));
                }
            }
        }
        Set<String> missing = used.stream()
                .filter(key -> !defined.contains(key))
                .collect(Collectors.toSet());
        assertTrue(missing.isEmpty(), "未定義のメッセージキー: " + missing);
    }

    private Set<String> loadKeys(Path file) throws IOException {
        Properties properties = new Properties();
        try (var reader = Files.newBufferedReader(file)) {
            properties.load(reader);
        }
        return new TreeSet<>(properties.stringPropertyNames());
    }
}