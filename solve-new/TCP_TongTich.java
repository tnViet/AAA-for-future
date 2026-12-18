import java.io.*;
import java.net.Socket;

public class TCP_TongTich {
    public static void main(String[] args) throws Exception {
        String host = "36.50.135.242";
        int port = 2207;
        String studentCode = "B21DCCN001"; // TODO: Thay bang MSV cua ban
        String qCode = "1Zrmq2Cb";

        try (Socket socket = new Socket(host, port)) {
            socket.setSoTimeout(5000);
            DataInputStream in = new DataInputStream(socket.getInputStream());
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());

            // a. Gui studentCode;qCode
            out.writeUTF(studentCode + ";" + qCode);
            out.flush();

            // b. Nhan 2 so nguyen a, b
            int a = in.readInt();
            int b = in.readInt();
            System.out.println("Nhan duoc: a=" + a + ", b=" + b);

            // c. Tinh tong, tich va gui lan luot theo dung thu tu
            int tong = a + b;
            int tich = a * b;
            System.out.println("Gui di: tong=" + tong + ", tich=" + tich);

            out.writeInt(tong);
            out.writeInt(tich);
            out.flush();
        }
    }
}
