package org.dgfoundation.amp.onepager.components.upload;

import org.apache.commons.fileupload.FileItem;
import org.apache.wicket.model.IModel;

import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * Holds a file that was uploaded but not yet attached to the activity.
 * <p>
 * {@link FileItem} is not serializable since Wicket 7, so it can't be kept in a plain
 * {@link org.apache.wicket.model.Model}. Wicket serializes the page between requests, so this model keeps the content
 * in a temporary file and only the reference to it is part of the page.
 */
public class FileItemModel implements IModel<FileItem> {

    private static final long serialVersionUID = 1L;

    private StoredFileItem fileItem;

    @Override
    public FileItem getObject() {
        return fileItem;
    }

    @Override
    public void setObject(FileItem fileItem) {
        try {
            this.fileItem = fileItem == null ? null : StoredFileItem.store(fileItem);
        } catch (IOException e) {
            throw new UncheckedIOException("Can't store the uploaded file " + fileItem.getName(), e);
        }
    }
}
