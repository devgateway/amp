package org.dgfoundation.amp.onepager.components.fields;

import org.apache.wicket.validation.IValidatable;
import org.apache.wicket.validation.ValidationError;
import org.apache.wicket.validation.IValidator;

public class LatAndLongValidator implements IValidator<String> {
    public LatAndLongValidator() {
        super();
    }

    public LatAndLongValidator(Double min, Double max) {
        super();
    }

    @Override
    public void validate(IValidatable<String> validatable) {
        String value = validatable.getValue();
        try {
            Double.parseDouble(value);
        } catch (NumberFormatException e) {
            validatable.error(new ValidationError().setMessage("The input must be a valid double."));
        }
    }
}
