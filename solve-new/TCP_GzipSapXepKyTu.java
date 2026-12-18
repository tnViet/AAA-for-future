import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public class TCP_GzipSapXepKyTu {
    public static void main(String[] args) throws Exception {
        String host = "36.50.135.242";
        int port = 2210;
        String studentCode = "B21DCCN001";  // TODO: Thay bang MSV cua ban
        String qCode = "GZCRC_LEN03";       // TODO: Thay bang qCode cua bai

        try (Socket socket = new Socket(host, port)) {
            socket.setSoTimeout(5000);

            // syncFlush = true de day du lieu nen qua socket ngay khi flush()
            GZIPOutputStream gzipOut = new GZIPOutputStream(socket.getOutputStream(), true);
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(gzipOut, StandardCharsets.UTF_8));

            // a. Gui studentCode;qCode ket thuc bang '\n'
            writer.write(studentCode + ";" + qCode + "\n");
            writer.flush();

            // b. Nhan 1 dong UTF-8 sau khi giai nen GZIP
            GZIPInputStream gzipIn = new GZIPInputStream(socket.getInputStream());
            BufferedReader reader = new BufferedReader(new InputStreamReader(gzipIn, StandardCharsets.UTF_8));
            String received = reader.readLine();
            System.out.println("Nhan duoc: " + received);

            if (received != null) {
                // c. Sap xep cac ky tu tang dan theo ma ASCII
                char[] chars = received.toCharArray();
                Arrays.sort(chars);
                String result = new String(chars);
                System.out.println("Gui di: " + result);

                writer.write(result + "\n");
                writer.flush();
                gzipOut.finish();
            }
        }
    }
}
