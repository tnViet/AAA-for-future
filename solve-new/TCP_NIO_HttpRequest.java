import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;

public class TCP_NIO_HttpRequest {

    private static void writeFully(SocketChannel channel, ByteBuffer buf) throws IOException {
        while (buf.hasRemaining()) {
            channel.write(buf);
        }
    }

    private static void readFully(SocketChannel channel, ByteBuffer buf) throws IOException {
        while (buf.hasRemaining()) {
            int n = channel.read(buf);
            if (n == -1) {
                throw new EOFException("Server dong ket noi truoc khi doc du du lieu");
            }
        }
    }

    private static void sendFrame(SocketChannel channel, String message) throws IOException {
        byte[] payload = message.getBytes(StandardCharsets.UTF_8);
        ByteBuffer buf = ByteBuffer.allocate(4 + payload.length);
        buf.putInt(payload.length);
        buf.put(payload);
        buf.flip();
        writeFully(channel, buf);
    }

    private static byte[] readFrameBytes(SocketChannel channel) throws IOException {
        ByteBuffer lenBuf = ByteBuffer.allocate(4);
        readFully(channel, lenBuf);
        lenBuf.flip();
        int len = lenBuf.getInt();

        ByteBuffer payloadBuf = ByteBuffer.allocate(len);
        readFully(channel, payloadBuf);
        return payloadBuf.array();
    }

    public static void main(String[] args) throws Exception {
        String host = "36.50.135.242";
        int port = 2211;
        String studentCode = "B21DCCN001"; // TODO: Thay bang MSV cua ban
        String qCode = "fkdRJYuX";         // TODO: Thay bang qCode cua bai

        try (SocketChannel channel = SocketChannel.open()) {
            channel.connect(new InetSocketAddress(host, port));
            channel.socket().setSoTimeout(5000);

            // a. Gui frame studentCode;qCode
            sendFrame(channel, studentCode + ";" + qCode);

            // b. Nhan dung 3 frame lien tiep va noi lai thanh HTTP request hoan chinh
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            for (int i = 0; i < 3; i++) {
                byte[] part = readFrameBytes(channel);
                baos.write(part);
            }
            String httpRequest = baos.toString(StandardCharsets.UTF_8.name());
            System.out.println("HTTP Request nhan duoc:\n" + httpRequest);

            // c. Trich xuat METHOD;PATH;HOST
            String[] lines = httpRequest.split("\r\n");
            String[] requestLineParts = lines[0].trim().split("\\s+");
            String method = requestLineParts[0];
            String path = requestLineParts[1];
            String reqHost = "";

            for (int i = 1; i < lines.length; i++) {
                String line = lines[i];
                if (line.isEmpty()) break;
                if (line.toLowerCase().startsWith("host:")) {
                    reqHost = line.substring(line.indexOf(':') + 1).trim();
                    break;
                }
            }

            String result = method + ";" + path + ";" + reqHost;
            System.out.println("Gui di: " + result);
            sendFrame(channel, result);
        }
    }
}
