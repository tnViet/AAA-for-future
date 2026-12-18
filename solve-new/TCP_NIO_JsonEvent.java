import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TCP_NIO_JsonEvent {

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

    private static String extractStringField(String json, String key) {
        Pattern p = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]*)\"");
        Matcher m = p.matcher(json);
        return m.find() ? m.group(1) : "";
    }

    private static String extractBooleanAsBit(String json, String key) {
        Pattern p = Pattern.compile("\"" + key + "\"\\s*:\\s*\"?(true|false)\"?", Pattern.CASE_INSENSITIVE);
        Matcher m = p.matcher(json);
        if (m.find()) {
            return m.group(1).equalsIgnoreCase("true") ? "1" : "0";
        }
        return "0";
    }

    public static void main(String[] args) throws Exception {
        String host = "36.50.135.242";
        int port = 2211;
        String studentCode = "B21DCCN001"; // TODO: Thay bang MSV cua ban
        String qCode = "ucpQ9zAh";         // TODO: Thay bang qCode cua bai

        try (SocketChannel channel = SocketChannel.open()) {
            channel.connect(new InetSocketAddress(host, port));
            channel.socket().setSoTimeout(5000);

            // a. Gui frame studentCode;qCode
            sendFrame(channel, studentCode + ";" + qCode);

            // b. Nhan dung 2 frame lien tiep va noi lai thanh chuoi JSON hoan chinh
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            for (int i = 0; i < 2; i++) {
                byte[] part = readFrameBytes(channel);
                baos.write(part);
            }
            String json = baos.toString(StandardCharsets.UTF_8.name());
            System.out.println("JSON nhan duoc: " + json);

            // c. Trich xuat event, user, ok -> event=<event>;user=<user>;ok=<0|1>
            String event = extractStringField(json, "event");
            String user = extractStringField(json, "user");
            String ok = extractBooleanAsBit(json, "ok");

            String result = "event=" + event + ";user=" + user + ";ok=" + ok;
            System.out.println("Gui di: " + result);
            sendFrame(channel, result);
        }
    }
}
