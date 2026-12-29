package org.dgfoundation.amp.onepager.components.upload;

import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.disk.DiskFileItem;
import org.apache.wicket.model.IModel;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;

/**
 * Holds a file that was uploaded but not yet attached to the activity.
 * <p>
 * {@link FileItem} is not serializable since Wicket 7, so it can't be kept in a plain
 * {@link org.apache.wicket.model.Model}. Wicket serializes the page between requests, so this model writes the
 * content of the file along with it. Otherwise the upload would be lost when the page is read back from the store.
 */
public class FileItemModel implements IModel<FileItem> {

    private static final long serialVersionUID = 1L;

    private transient FileItem fileItem;

    @Override
    public FileItem getObject() {
        return fileItem;
    }

    @Override
    public void setObject(FileItem fileItem) {
        this.fileItem = fileItem;
    }

    private void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
        out.writeBoolean(fileItem != null);
        if (fileItem != null) {
            out.writeObject(fileItem.getFieldName());
            out.writeObject(fileItem.getContentType());
            out.writeObject(fileItem.getName());
            out.writeObject(fileItem.get());
        }
    }

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        if (in.readBoolean()) {
            String fieldName = (String) in.readObject();
            String contentType = (String) in.readObject();
            String name = (String) in.readObject();
            byte[] content = (byte[]) in.readObject();
            // the threshold is never exceeded, so the content stays in memory
            fileItem = new DiskFileItem(fieldName, contentType, false, name, content.length + 1, null);
            try (OutputStream itemStream = fileItem.getOutputStream()) {
                itemStream.write(content);
            }
        }
    }
}
