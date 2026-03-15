package net.yura.ios;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.MalformedURLException;
import java.util.Arrays;
import java.util.Collections;
import java.util.Enumeration;
import javax.microedition.io.file.FileConnection;
import apple.foundation.NSBundle;

public class BundleConnection implements FileConnection {

    private File path;

    public BundleConnection(String path) throws IOException {
        String main = iOSUtil.MAIN_BUNDLE.resourcePath();
        this.path = new File(main + "/" + path);
    }

    /**
     * @return -1 if the file system is not accessible
     */
    @Override
    public long availableSize() {
        return -1; // path.getUsableSpace();
    }

    @Override
    public boolean canRead() {
        return path.canRead();
    }

    @Override
    public boolean canWrite() {
        return false;
    }

    @Override
    public void create() throws IOException {
        throw new SecurityException("can not write to bundle");
    }

    @Override
    public void delete() throws IOException {
        throw new SecurityException("can not delete from bundle");
    }

    @Override
    public long directorySize(boolean includeSubDirs) throws IOException {
        if (path.isFile()) {
            throw new IOException("can not call on file");
        }
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean exists() {
        return path.exists();
    }

    @Override
    public long fileSize() throws IOException {
        return path.length();
    }

    @Override
    public String getName() {
        return path.getName();
    }

    @Override
    public String getPath() {
        return path.getPath();
    }

    @Override
    public String getURL() {
        try {
            return path.toURI().toURL().toString();
        }
        catch (MalformedURLException ex) {
            throw new IllegalStateException(ex);
        }
    }

    @Override
    public boolean isDirectory() {
        return path.isDirectory();
    }

    @Override
    public boolean isHidden() {
        return path.isHidden();
    }

    @Override
    public boolean isOpen() {
        throw new UnsupportedOperationException();
    }

    @Override
    public long lastModified() {
        return path.lastModified();
    }

    /**
     * @return hidden files are not returned, Directories are denoted with a trailing slash "/" in their returned name.
     */
    @Override
    public Enumeration list() throws IOException {
        String[] list = path.list();
        // TODO add trailing "/" to directories
        // TODO do not return hidden files
        return Collections.enumeration(Arrays.asList(list));
    }

    @Override
    public Enumeration list(String filter, boolean includeHidden) throws IOException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void mkdir() throws IOException {
        throw new SecurityException("not not write here");
    }

    @Override
    public DataInputStream openDataInputStream() throws IOException {
        return new DataInputStream(openInputStream());
    }

    @Override
    public DataOutputStream openDataOutputStream() throws IOException {
        throw new SecurityException("not not write here");
    }

    @Override
    public InputStream openInputStream() throws IOException {
        return new FileInputStream(path);
    }

    @Override
    public OutputStream openOutputStream() throws IOException {
        throw new SecurityException("not not write here");
    }

    @Override
    public OutputStream openOutputStream(long byteOffset) throws IOException {
        throw new SecurityException("not not write here");
    }

    @Override
    public void rename(String newName) throws IOException {
        throw new SecurityException("not not write here");
    }

    @Override
    public void setFileConnection(String fileName) throws IOException {
        if (fileName.equals("..")) {
            throw new UnsupportedOperationException();
        }
        throw new UnsupportedOperationException();
    }

    @Override
    public void setHidden(boolean hidden) throws IOException {
        throw new SecurityException("not not write here");
    }

    @Override
    public void setReadable(boolean readable) throws IOException {
        // do nothing
    }

    @Override
    public void setWritable(boolean writable) throws IOException {
        throw new SecurityException("not not write here");
    }

    /**
     * @return -1 if the file system is not accessible.
     */
    @Override
    public long totalSize() {
        return -1; // path.getTotalSpace();
    }

    @Override
    public void truncate(long byteOffset) throws IOException {
        throw new SecurityException("not not write here");
    }

    /**
     * @return -1 if the file system is not accessible
     */
    @Override
    public long usedSize() {
        return -1; // path.getTotalSpace() - path.getFreeSpace();
    }

    @Override
    public void close() throws IOException {
        // dont need to do anything
    }

    @Override
    public String toString() {
        return path.toString();
    }
}
