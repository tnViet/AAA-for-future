import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public class TCP_GzipDaoNguocBase64 {
    public static void main(String[] args) throws Exception {
        String host = "36.50.135.242";
        int port = 2210;
        String studentCode = "B21DCCN001"; // TODO: Thay bang MSV cua ban
        String qCode = "GZLEN01";          // TODO: Thay bang qCode cua bai

        try (Socket socket = new Socket(host, port)) {
            socket.setSoTimeout(5000);

            // Dung syncFlush = true de flush() day du lieu nen qua mang ngay lap tuc (tranh timeout)
            GZIPOutputStream gzipOut = new GZIPOutputStream(socket.getOutputStream(), true);
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(gzipOut, StandardCharsets.UTF_8));

            // a. Gui studentCode;qCode ket thuc bang '\n'
            String req = studentCode + ";" + qCode;
            writer.write(req + "\n");
            writer.flush();

            // b. Tao GZIPInputStream SAU khi gui (tranh deadlock cho GZIP header) va doc 1 dong UTF-8
            GZIPInputStream gzipIn = new GZIPInputStream(socket.getInputStream());
            BufferedReader reader = new BufferedReader(new InputStreamReader(gzipIn, StandardCharsets.UTF_8));
            String received = reader.readLine();
            System.out.println("Nhan duoc: " + received);

            if (received != null) {
                // c. Dao nguoc chuoi -> ma hoa Base64 -> gui <reversed_string>|<base64_string>
                String reversed = new StringBuilder(received).reverse().toString();
                String base64 = Base64.getEncoder().encodeToString(reversed.getBytes(StandardCharsets.UTF_8));
                String result = reversed + "|" + base64;
                System.out.println("Gui di: " + result);

                writer.write(result + "\n");
                writer.flush();
                gzipOut.finish();
            }
        }
    }
}
