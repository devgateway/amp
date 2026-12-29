package org.dgfoundation.amp.onepager;

import org.apache.wicket.extensions.markup.html.form.DateTextField;
import org.apache.wicket.markup.html.form.TextField;
import org.apache.wicket.util.tester.WicketTester;
import org.dgfoundation.amp.onepager.components.fields.AmpFieldPanel;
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
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Wicket 6 and 7 accepted "onchange" as an AJAX event name. Since Wicket 8 the name must be "change": with the prefix
 * the code compiles and the page renders, but the browser never sends the value of the field.
 */
public class AjaxEventNamesTest {

    private static final Pattern PREFIXED_EVENT =
            Pattern.compile("(?:\\w*Behavior|\\w*Behaviour)\\s*(?:<[^>]*>)?\\s*\\(\\s*(?:\\w+\\s*,\\s*)?\"on[a-z]+\"");

    @Test
    public void behaviorsDoNotUsePrefixedEventNames() throws IOException {
        List<Path> sources;
        try (Stream<Path> files = Files.walk(Paths.get("src/main/java/org/dgfoundation/amp"))) {
            sources = files.filter(p -> p.toString().endsWith(".java")).collect(Collectors.toList());
        }
        assertTrue(sources.size() > 300, "sources not found, is the working directory the amp module?");

        List<String> found = new ArrayList<>();
        for (Path source : sources) {
            String code = withoutComments(new String(Files.readAllBytes(source), StandardCharsets.UTF_8));
            Matcher matcher = PREFIXED_EVENT.matcher(code);
            while (matcher.find()) {
                found.add(source.getFileName() + ": " + matcher.group());
            }
        }
        assertEquals(List.of(), found);
    }

    @Test
    public void formFieldsUseRealEventNames() {
        WicketTester tester = new WicketTester();
        try {
            assertEquals("blur", AmpFieldPanel.getActionMonitored(new TextField<String>("text")));
            assertEquals("change", AmpFieldPanel.getActionMonitored(new DateTextField("date")));
        } finally {
            tester.destroy();
        }
    }

    private static String withoutComments(String code) {
        return code.replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("(?m)//.*$", "");
    }
}
