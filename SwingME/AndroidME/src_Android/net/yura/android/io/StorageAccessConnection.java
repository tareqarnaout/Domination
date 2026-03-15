package net.yura.android.io;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.DocumentsContract;
import android.provider.OpenableColumns;
import net.yura.android.AndroidMeApp;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Enumeration;
import java.util.List;
import java.util.Vector;
import javax.microedition.io.file.FileConnection;

/**
 * Android Storage Access Framework, (the worst pile of shit in the world)
 * more info: https://github.com/K1rakishou/Fuck-Storage-Access-Framework
 */
public class StorageAccessConnection implements FileConnection {

    private String uri;
    private Uri documentUri;

    public StorageAccessConnection(String uri) {
        setFileConnection(uri);
    }

    @Override
    public void setFileConnection(String fileName) {
        uri = fileName;
        documentUri = getAndroidDocumentUri();
    }

    @Override
    public String getURL() {
        return uri;
    }

    /**
     * This url was created by the app, the app does not know about how on crack android api urls are
     * so this url is created using the simple way of add the filename to the end of a url.
     * @see androidx.documentfile.provider.DocumentFile#findFile(String)
     */
    private Uri getAndroidDocumentUri() {

        // some examples of what this method generates:
        // treeUri     = content://com.android.externalstorage.documents/tree/primary%3ADomination%20Maps
        // documentUri = content://com.android.externalstorage.documents/tree/primary%3ADomination%20Maps/document/primary%3ADomination%20Maps
        // childrenUri = content://com.android.externalstorage.documents/tree/primary%3ADomination%20Maps/document/primary%3ADomination%20Maps/children
        // file space  = content://com.android.externalstorage.documents/tree/primary%3ADomination%20Maps/document/primary%3ADomination%20Maps%2FLima%20v1.map
        // file in dir = content://com.android.externalstorage.documents/tree/primary%3ADomination%20Maps/document/primary%3ADomination%20Maps%2Fpreview%2Fgodstorm.jpg

        Uri androidDocumentUri = Uri.parse(uri);

        List<String> pathSegments = androidDocumentUri.getPathSegments();
        int paths = pathSegments.size();
        while (!DocumentsContract.isDocumentUri(AndroidMeApp.getContext(), androidDocumentUri)) {
            String androidUri = androidDocumentUri.toString();
            int lastSlash = androidUri.lastIndexOf('/');
            if (lastSlash < 0) {
                throw new IllegalArgumentException("unable to make doc uri: " + uri);
            }
            androidDocumentUri = Uri.parse(androidUri.substring(0, lastSlash));
            paths--;
        }

        while (paths != pathSegments.size()) {
            String fileName = pathSegments.get(paths);
            paths++;

            // there seems to be no better way to get the Uri for a specific file by name then iterate over all children
            // android really have created the worst API in the whole world for accessing files, what retards
            Uri childrenDocumentsUri = DocumentsContract.buildChildDocumentsUriUsingTree(androidDocumentUri, DocumentsContract.getDocumentId(androidDocumentUri));

            ContentResolver resolver = AndroidMeApp.getIntance().getContentResolver();
            Cursor c = null;
            try {
                c = resolver.query(childrenDocumentsUri, new String[]{DocumentsContract.Document.COLUMN_DISPLAY_NAME, DocumentsContract.Document.COLUMN_DOCUMENT_ID}, null, null, null);
                Uri childDocumentUri = null;
                while (c.moveToNext()) {
                    String displayName = c.getString(0);
                    if (fileName.equals(displayName)) {
                        String documentId = c.getString(1);
                        childDocumentUri = DocumentsContract.buildDocumentUriUsingTree(androidDocumentUri, documentId);
                        break;
                    }
                }
                if (childDocumentUri == null) {
                    // oh shit, we were unable to convert this url into and android one, this file must not exist
                    return null;
                }
                else {
                    androidDocumentUri = childDocumentUri;
                }
            }
            finally {
                close(c);
            }
        }

        return androidDocumentUri;
    }

    @Override
    public String getName() {
        if (documentUri != null) {
            Cursor cursor = AndroidMeApp.getIntance().getContentResolver().query(documentUri, null, null, null, null, null);
            try {
                if (cursor != null && cursor.moveToFirst()) {
                    int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    return cursor.getString(nameIndex);
                }
            }
            finally {
                close(cursor);
            }
        }
        // fall back to taking the last segment from the url
        return uri.substring(uri.lastIndexOf('/') + 1);
    }

    @Override
    public long fileSize() throws IOException {
        if (documentUri != null) {
            Cursor cursor = AndroidMeApp.getIntance().getContentResolver().query(documentUri, null, null, null, null, null);
            try {
                if (cursor != null && cursor.moveToFirst()) {
                    int sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE);
                    return cursor.isNull(sizeIndex) ? -1 : cursor.getInt(sizeIndex);
                }
            }
            finally {
                close(cursor);
            }
        }
        return -1;
    }

    /**
     * @see androidx.documentfile.provider.DocumentsContractApi19#exists(Context, Uri)
     */
    @Override
    public boolean exists() {
        return documentUri != null;
    }

    /**
     * @see androidx.documentfile.provider.DocumentsContractApi19#isDirectory(Context, Uri)
     */
    @Override
    public boolean isDirectory() {
        return DocumentsContract.Document.MIME_TYPE_DIR.equals(getMimeType());
    }

    /**
     * @see androidx.documentfile.provider.DocumentsContractApi19#queryForString(Context, Uri, String, String)
     */
    private String getMimeType() {
        if (documentUri != null) {
            ContentResolver resolver = AndroidMeApp.getIntance().getContentResolver();
            Cursor c = null;
            try {
                c = resolver.query(documentUri, new String[]{DocumentsContract.Document.COLUMN_MIME_TYPE}, null, null, null);
                if (c.moveToFirst() && !c.isNull(0)) {
                    String mimeType = c.getString(0);
                    return mimeType;
                }
            }
            finally {
                close(c);
            }
        }
        return null;
    }

    /**
     * @see androidx.documentfile.provider.DocumentsContractApi19#queryForLong(Context, Uri, String, long)
     */
    @Override
    public long lastModified() {
        if (documentUri != null) {
            final ContentResolver resolver = AndroidMeApp.getIntance().getContentResolver();
            Cursor c = null;
            try {
                c = resolver.query(documentUri, new String[]{DocumentsContract.Document.COLUMN_LAST_MODIFIED}, null, null, null);
                if (c.moveToFirst() && !c.isNull(0)) {
                    return c.getLong(0);
                }
            } finally {
                close(c);
            }
        }
        return 0L;
    }

    /**
     * @see androidx.documentfile.provider.DocumentsContractApi19#closeQuietly(AutoCloseable)
     */
    private static void close(Cursor cursor) {
        if (cursor != null) {
            cursor.close();
        }
    }

    @Override
    public Enumeration list() throws IOException {
        return list(null, false);
    }

    private static final Vector EMPTY_VECTOR = new Vector(0);

    /**
     * @see androidx.documentfile.provider.TreeDocumentFile#listFiles()
     */
    @Override
    public Enumeration list(String filter, boolean includeHidden) throws IOException {
        // TODO support filter and hidden files
        if (documentUri == null) { return EMPTY_VECTOR.elements(); }

        Uri childDocumentsUri = DocumentsContract.buildChildDocumentsUriUsingTree(documentUri, DocumentsContract.getDocumentId(documentUri));
        ContentResolver contentResolver = AndroidMeApp.getIntance().getContentResolver();
        Cursor c = contentResolver.query(childDocumentsUri, new String[]{DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME, DocumentsContract.Document.COLUMN_MIME_TYPE}, null, null, null);
        return new CursorEnumeration(c);
    }

    private static class CursorEnumeration implements Enumeration<String> {

        Cursor cursor;
        boolean hasNext;

        public CursorEnumeration(Cursor cursor) {
            this.cursor = cursor;
            this.hasNext = cursor.moveToNext();
        }

        @Override
        public boolean hasMoreElements() {
            return hasNext;
        }

        @Override
        public String nextElement() {
            final String name = cursor.getString(1);
            final String mime = cursor.getString(2);

            hasNext = cursor.moveToNext();
            return DocumentsContract.Document.MIME_TYPE_DIR.equals(mime) ? name + "/" : name;
        }

        @Override
        protected void finalize() {
            close(cursor);
        }
    }

    @Override
    public DataInputStream openDataInputStream() throws IOException {
        return new DataInputStream(openInputStream());
    }

    @Override
    public DataOutputStream openDataOutputStream() throws IOException {
        return new DataOutputStream(openOutputStream());
    }

    @Override
    public InputStream openInputStream() throws IOException {
        return AndroidMeApp.getIntance().getContentResolver().openInputStream(documentUri);
    }

    @Override
    public OutputStream openOutputStream() throws IOException {
        return AndroidMeApp.getIntance().getContentResolver().openOutputStream(documentUri);
    }







    @Override
    public void mkdir() throws IOException {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getPath() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isHidden() {
        // COLUMN_FLAGS
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isOpen() {
        throw new UnsupportedOperationException();
    }

    @Override
    public long availableSize() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean canRead() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean canWrite() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void create() throws IOException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void delete() throws IOException {
        throw new UnsupportedOperationException();
    }

    @Override
    public long directorySize(boolean includeSubDirs) throws IOException {
        throw new UnsupportedOperationException();
    }

    @Override
    public OutputStream openOutputStream(long byteOffset) throws IOException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void rename(String newName) throws IOException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setHidden(boolean hidden) throws IOException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setReadable(boolean readable) throws IOException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setWritable(boolean writable) throws IOException {
        throw new UnsupportedOperationException();
    }

    @Override
    public long totalSize() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void truncate(long byteOffset) throws IOException {
        throw new UnsupportedOperationException();
    }

    @Override
    public long usedSize() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void close() throws IOException {

    }
}
