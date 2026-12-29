package org.dgfoundation.amp.onepager.components.upload;

import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.disk.DiskFileItem;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class FileItemModelTest {

    @Test
    public void uploadedFileSurvivesPageSerialization() throws Exception {
        byte[] content = new byte[100_000];
        content[99_999] = 7;
        DiskFileItem item = new DiskFileItem("file", "image/png", false, "map.png", 1024, null);
        try (OutputStream out = item.getOutputStream()) {
            out.write(content);
        }
        FileItemModel model = new FileItemModel();
        model.setObject(item);

        FileItem restored = copy(model).getObject();

        assertEquals("map.png", restored.getName());
        assertEquals("image/png", restored.getContentType());
        assertEquals("file", restored.getFieldName());
        assertEquals(content.length, restored.getSize());
        assertArrayEquals(content, restored.get());
        assertArrayEquals(content, restored.getInputStream().readAllBytes());
    }

    @Test
    public void emptyModelStaysEmpty() throws Exception {
        assertNull(copy(new FileItemModel()).getObject());
    }

    private static FileItemModel copy(FileItemModel model) throws IOException, ClassNotFoundException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(model);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            return (FileItemModel) in.readObject();
        }
    }
}
