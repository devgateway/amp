package org.dgfoundation.amp.onepager.helper;

import org.apache.commons.fileupload.disk.DiskFileItem;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/** Documents added to the activity form are stored with the page between requests. */
public class TemporaryDocumentTest {

    private static final byte[] CONTENT = "some content".getBytes(StandardCharsets.UTF_8);

    @Test
    public void newDocumentKeepsItsFileWhenThePageIsStored() throws Exception {
        DiskFileItem item = new DiskFileItem("file", "text/plain", false, "notes.txt", 1024, null);
        try (OutputStream out = item.getOutputStream()) {
            out.write(CONTENT);
        }
        TemporaryActivityDocument document = new TemporaryActivityDocument();
        document.setTitle("Notes");
        document.setFile(item);

        TemporaryActivityDocument restored = copy(document);

        assertEquals("Notes", restored.getTitle());
        assertEquals("notes.txt", restored.getFile().getClientFileName());
        assertEquals(CONTENT.length, restored.getFile().getSize());
        assertArrayEquals(CONTENT, restored.getFile().getInputStream().readAllBytes());
    }

    @Test
    public void downloadLinkOfANewDocumentCanBeStored() throws Exception {
        DiskFileItem item = new DiskFileItem("file", "text/plain", false, "notes.txt", 1024, null);
        try (OutputStream out = item.getOutputStream()) {
            out.write(CONTENT);
        }
        TemporaryDocument document = new TemporaryDocument();
        document.setFile(item);

        DownloadResourceStream<?> restored = copy(new DownloadResourceStream<>(document, "notes.txt"));

        assertArrayEquals(CONTENT, restored.getInputStream().readAllBytes());
    }

    @Test
    public void webLinkHasNoFile() throws Exception {
        assertNull(copy(new TemporaryDocument()).getFile());
    }

    @SuppressWarnings("unchecked")
    private static <T> T copy(T object) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(object);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            return (T) in.readObject();
        }
    }
}
