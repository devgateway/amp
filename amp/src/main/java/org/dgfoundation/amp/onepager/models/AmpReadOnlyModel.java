package org.dgfoundation.amp.onepager.models;

import org.apache.wicket.model.IModel;

public class AmpReadOnlyModel<T> implements IModel<T> {
    private transient T object;
    
    public AmpReadOnlyModel(T o) {
        this.object = o;
    }

    @Override
    public T getObject() {
        return object;
    }

}
