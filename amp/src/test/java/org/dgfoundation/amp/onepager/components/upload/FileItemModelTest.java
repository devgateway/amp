package org.dgfoundation.amp.onepager.components.upload;

import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.disk.DiskFileItem;
import org.junit.jupiter.api.Test;

import javax.servlet.http.HttpSession;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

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
    public void contentIsNotStoredWithThePage() throws Exception {
        FileItemModel model = new FileItemModel();
        model.setObject(new FileItemEx("big.bin", "application/octet-stream",
                new ByteArrayInputStream(new byte[5_000_000]), null));

        assertTrue(serialize(model).length < 2_000);
    }

    /** Renaming an existing document adds it again with the content read from the repository. */
    @Test
    public void contentOfAnExistingDocumentIsKept() throws Exception {
        byte[] content = {1, 2, 3};
        FileItemModel model = new FileItemModel();
        model.setObject(new FileItemEx("report.pdf", "application/pdf", new ByteArrayInputStream(content), null));

        FileItem restored = copy(model).getObject();

        assertEquals("report.pdf", restored.getName());
        assertEquals(content.length, restored.getSize());
        assertArrayEquals(content, restored.get());
        // reading it again gives the same content
        assertArrayEquals(content, restored.getInputStream().readAllBytes());
    }

    @Test
    public void storedFileIsNotCopiedAgain() {
        FileItemModel model = new FileItemModel();
        model.setObject(new FileItemEx("a.txt", "text/plain", new ByteArrayInputStream(new byte[1]), null));
        FileItemModel other = new FileItemModel();
        other.setObject(model.getObject());

        assertSame(model.getObject(), other.getObject());
    }

    @Test
    public void itemWithoutContentIsEmpty() {
        FileItemModel model = new FileItemModel();
        model.setObject(new FileItemEx("http://example.org", null, null, null));

        assertEquals(0, model.getObject().getSize());
    }

    @Test
    public void filesAreDeletedWhenTheSessionEnds() throws Exception {
        File file = File.createTempFile("amp-upload-test", ".tmp");
        HttpSession session = mock(HttpSession.class);
        StoredFileItem.SessionFiles sessionFiles = StoredFileItem.SessionFiles.of(session);
        verify(session).setAttribute(any(), same(sessionFiles));
        sessionFiles.add(file);
        assertTrue(file.exists());

        sessionFiles.valueUnbound(null);

        assertFalse(file.exists());
    }

    @Test
    public void emptyModelStaysEmpty() throws Exception {
        assertNull(copy(new FileItemModel()).getObject());
    }

    private static FileItemModel copy(FileItemModel model) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(serialize(model)))) {
            return (FileItemModel) in.readObject();
        }
    }

    private static byte[] serialize(FileItemModel model) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(model);
        }
        return bytes.toByteArray();
    }
}
