package javax.microedition.io;

import net.yura.ios.BundleConnection;
import net.yura.ios.iOSUtil;
import net.yura.midp.io.HttpConnectionImpl;
import net.yura.midp.io.HttpsConnectionImpl;
import net.yura.midp.io.JavaFileConnection;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class Connector {
    public static final int READ = 0x01;
    public static final int WRITE = 0x02;
    public static final int READ_WRITE = READ | WRITE;

    private static final String PROTOCOL_FILE = "file:";
    private static final String PROTOCOL_SOCKET = "socket:";
    private static final String PROTOCOL_SSL = "ssl:";
    private static final String PROTOCOL_HTTP = "http:";
    private static final String PROTOCOL_HTTPS = "https:";
    private static final String PROTOCOL_SMS = "sms:";

    public static final Connection open(String name) throws IOException {
        return open(name, READ_WRITE);
    }

    public static final Connection open(String name, int mode) throws IOException {
        return open(name, mode, false);
    }

    // TODO support timeouts for connections
    public static final Connection open(String name, int mode, boolean timeouts) throws IOException {
        Connection connection = null;
        if (name.startsWith(iOSUtil.PROTOCOL_ASSET)) {
            connection = new BundleConnection(name.substring( iOSUtil.PROTOCOL_ASSET.length() ));
        }
        else if (name.startsWith(PROTOCOL_FILE)) {
            connection = new JavaFileConnection(name);
        }
        else if (name.startsWith(PROTOCOL_SOCKET)) {
            //connection = getSocketConnection(name);
        }
        else if (name.startsWith(PROTOCOL_SSL)) {
            //connection = getSSLSocketConnection(name);
        }
        else if (name.startsWith(PROTOCOL_SMS)) {
            //connection =  new MessageConnectionImpl(name);
        }
        else if (name.startsWith(PROTOCOL_HTTP)) {
            connection =  new HttpConnectionImpl(name, mode);
        }
        else if (name.startsWith(PROTOCOL_HTTPS)) {
            connection =  new HttpsConnectionImpl(name, mode);
        }
        else {
            //connection = new AndroidURLConnection(name);
        }

        if (connection == null) {
            throw new UnsupportedOperationException(name);
        }

        return connection;
    }

    public static final DataInputStream openDataInputStream(String name) throws IOException {
        return new DataInputStream(openInputStream(name));
    }

    public static final DataOutputStream openDataOutputStream(String name) throws IOException {
        return new DataOutputStream(openOutputStream(name));
    }

    public static final InputStream openInputStream(String name) throws IOException {
        Connection connection = open(name, READ);
        return ((InputConnection) connection).openInputStream();
    }

    public static final OutputStream openOutputStream(String name) throws IOException {
        Connection connection = open(name, WRITE);
        return ((OutputConnection) connection).openOutputStream();
    }
/*
    private static Connection getSocketConnection(String name) throws IOException {
        int portSepIndex = name.lastIndexOf(':');
        int port = Integer.parseInt(name.substring(portSepIndex + 1));
        String host = name.substring( (PROTOCOL_SOCKET+"//").length(), portSepIndex);

        if (host.length() > 0) {
            return new SocketConnection(host, port);
        } else {
            return new ServerSocketConnection(port);
        }
    }

    private static Connection getSSLSocketConnection(String name) throws IOException {
        int portSepIndex = name.lastIndexOf(':');
        int port = Integer.parseInt(name.substring(portSepIndex + 1));
        String host = name.substring( (PROTOCOL_SSL+"//").length(), portSepIndex);

        java.net.Socket socket = javax.net.ssl.SSLSocketFactory.getDefault().createSocket(host,port);
        return new SocketConnection(socket);
    }
*/
}
