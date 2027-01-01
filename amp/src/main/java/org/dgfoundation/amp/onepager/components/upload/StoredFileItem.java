package org.dgfoundation.amp.onepager.components.upload;

import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.FileItemHeaders;
import org.apache.wicket.request.cycle.RequestCycle;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpSessionBindingEvent;
import javax.servlet.http.HttpSessionBindingListener;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.HashSet;
import java.util.Set;

/**
 * An uploaded file whose content is in a temporary file, so that only a reference to it is stored with the page.
 * The temporary file is deleted when the session of the user ends.
 */
public class StoredFileItem implements FileItem, Serializable {

    private static final long serialVersionUID = 1L;

    private final File file;
    private final String name;
    private final String contentType;
    private String fieldName;
    private boolean formField;

    private StoredFileItem(File file, FileItem original) {
        this.file = file;
        this.name = original.getName();
        this.contentType = original.getContentType();
        this.fieldName = original.getFieldName();
        this.formField = original.isFormField();
    }

    /** Copies the content of the given item, unless it is already stored. */
    public static StoredFileItem store(FileItem item) throws IOException {
        if (item instanceof StoredFileItem) {
            return (StoredFileItem) item;
        }
        File file = Files.createTempFile("amp-upload-", ".tmp").toFile();
        try (InputStream content = item.getInputStream()) {
            // items made from a web link have no content
            if (content != null) {
                Files.copy(content, file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException | RuntimeException e) {
            Files.deleteIfExists(file.toPath());
            throw e;
        }
        RequestCycle cycle = RequestCycle.get();
        if (cycle != null && cycle.getRequest().getContainerRequest() instanceof HttpServletRequest) {
            SessionFiles.of(((HttpServletRequest) cycle.getRequest().getContainerRequest()).getSession()).add(file);
        } else {
            file.deleteOnExit();
        }
        return new StoredFileItem(file, item);
    }

    @Override
    public InputStream getInputStream() throws IOException {
        return Files.newInputStream(file.toPath());
    }

    @Override
    public byte[] get() {
        try {
            return Files.readAllBytes(file.toPath());
        } catch (IOException e) {
            throw new IllegalStateException("Can't read the uploaded file " + name, e);
        }
    }

    @Override
    public String getString() {
        return new String(get(), Charset.defaultCharset());
    }

    @Override
    public String getString(String encoding) {
        return new String(get(), Charset.forName(encoding));
    }

    @Override
    public void write(File target) throws IOException {
        Files.copy(file.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    @Override
    public OutputStream getOutputStream() throws IOException {
        return Files.newOutputStream(file.toPath());
    }

    @Override
    public void delete() {
        file.delete();
    }

    @Override
    public long getSize() {
        return file.length();
    }

    @Override
    public boolean isInMemory() {
        return false;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getContentType() {
        return contentType;
    }

    @Override
    public String getFieldName() {
        return fieldName;
    }

    @Override
    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    @Override
    public boolean isFormField() {
        return formField;
    }

    @Override
    public void setFormField(boolean formField) {
        this.formField = formField;
    }

    @Override
    public FileItemHeaders getHeaders() {
        return null;
    }

    @Override
    public void setHeaders(FileItemHeaders headers) {
    }

    /** The temporary files of one session. The servlet container calls valueUnbound when the session ends. */
    static class SessionFiles implements HttpSessionBindingListener, Serializable {

        private static final long serialVersionUID = 1L;
        private static final String ATTRIBUTE = SessionFiles.class.getName();

        private final Set<File> files = new HashSet<>();

        static synchronized SessionFiles of(HttpSession session) {
            SessionFiles sessionFiles = (SessionFiles) session.getAttribute(ATTRIBUTE);
            if (sessionFiles == null) {
                sessionFiles = new SessionFiles();
                session.setAttribute(ATTRIBUTE, sessionFiles);
            }
            return sessionFiles;
        }

        synchronized void add(File file) {
            files.add(file);
        }

        @Override
        public void valueBound(HttpSessionBindingEvent event) {
        }

        @Override
        public synchronized void valueUnbound(HttpSessionBindingEvent event) {
            files.forEach(File::delete);
            files.clear();
        }
    }
}
