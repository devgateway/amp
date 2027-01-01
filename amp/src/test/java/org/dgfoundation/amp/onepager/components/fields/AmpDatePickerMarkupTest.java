package org.dgfoundation.amp.onepager.components.fields;

import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class AmpDatePickerMarkupTest {

    /** Without the type Wicket 9 refuses to render a date field, and with it the whole activity form. */
    @Test
    public void dateInputHasAType() throws Exception {
        try (InputStream in = AmpDatePickerFieldPanel.class.getResourceAsStream("AmpDatePickerFieldPanel.html")) {
            String markup = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            assertTrue(markup.matches("(?s).*<input type=\"text\"[^>]*wicket:id=\"date\".*"), markup);
        }
    }
}
