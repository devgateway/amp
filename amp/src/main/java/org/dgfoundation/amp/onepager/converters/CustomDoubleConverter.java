package org.dgfoundation.amp.onepager.converters;

import org.apache.wicket.util.convert.ConversionException;
import org.apache.wicket.util.convert.converter.AbstractNumberConverter;
import org.apache.wicket.util.convert.converter.DoubleConverter;
import org.digijava.module.aim.helper.FormatHelper;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Created by esoliani on 24/03/16.
 */
public final class CustomDoubleConverter extends AbstractNumberConverter<Double> {

    public static final CustomDoubleConverter INSTANCE = new CustomDoubleConverter();

    @Override
    protected NumberFormat newNumberFormat(Locale locale) {
        return FormatHelper.getDecimalFormat(true);
    }

    @Override
    protected Class<Double> getTargetType() {
        return Double.class;
    }

    @Override
    public Double convertToObject(String value, Locale locale) throws ConversionException {
        
        DecimalFormat formatter = FormatHelper.getDecimalFormat(true);
        DoubleConverter converter = new FormattedDoubleConverter(formatter);
        try {
            return converter.convertToObject(value, locale);
        } catch (ConversionException e) {
            throw newCustomMessageException(e, formatter.toLocalizedPattern());
        }
    }

    private static ConversionException newCustomMessageException(final ConversionException e, String formatPattern) {
        final ConversionException conv = new ConversionException("DoubleFormatConverter", e);
        conv.setResourceKey("DoubleFormatConverter");
        conv.setVariable("format", formatPattern);
        
        return conv;
    }
}
