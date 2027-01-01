package org.dgfoundation.amp.onepager;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Since Wicket 7 the page fails to render when a component overrides one of these methods without calling super.
 */
public class LifecycleOverridesTest {

    private static final Pattern OVERRIDE = Pattern.compile(
            "(?:public|protected)\\s+(?:final\\s+)?void\\s+"
                    + "(onInitialize|onConfigure|onBeforeRender|onAfterRender|onRemove|onReAdd)\\s*\\(\\s*\\)\\s*\\{");

    @Test
    public void overridesCallSuper() throws IOException {
        List<String> found = new ArrayList<>();
        for (String directory : List.of("onepager", "permissionmanager")) {
            List<Path> sources;
            try (Stream<Path> files = Files.walk(Paths.get("src/main/java/org/dgfoundation/amp", directory))) {
                sources = files.filter(p -> p.toString().endsWith(".java")).collect(Collectors.toList());
            }
            for (Path source : sources) {
                String code = new String(Files.readAllBytes(source), StandardCharsets.UTF_8)
                        .replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("(?m)//.*$", "");
                Matcher matcher = OVERRIDE.matcher(code);
                while (matcher.find()) {
                    if (!body(code, matcher.end()).contains("super." + matcher.group(1) + "()")) {
                        found.add(source.getFileName() + ": " + matcher.group(1));
                    }
                }
            }
        }
        assertEquals(List.of(), found);
    }

    private static String body(String code, int start) {
        int depth = 1;
        int end = start;
        while (depth > 0) {
            char c = code.charAt(end++);
            depth += c == '{' ? 1 : c == '}' ? -1 : 0;
        }
        return code.substring(start, end);
    }
}
