package org.dgfoundation.amp.onepager.converters;

import org.apache.wicket.util.convert.converter.DoubleConverter;

import java.text.NumberFormat;
import java.util.Locale;

/** A {@link DoubleConverter} that always uses the given number format. */
public class FormattedDoubleConverter extends DoubleConverter {

    private static final long serialVersionUID = 1L;

    private final NumberFormat format;

    public FormattedDoubleConverter(NumberFormat format) {
        this.format = format;
    }

    @Override
    protected NumberFormat newNumberFormat(Locale locale) {
        return format;
    }
}
