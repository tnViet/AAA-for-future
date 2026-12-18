import TCP.Laptop;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class TCP_Laptop {
    public static void main(String[] args) throws Exception {
        String host = "36.50.135.242";
        int port = 2209;
        String studentCode = "B21DCCN001"; // TODO: Thay bang MSV cua ban
        String qCode = "yKPvrGO7";

        try (Socket socket = new Socket(host, port)) {
            socket.setSoTimeout(5000);
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

            // 1. Gui chuoi studentCode;qCode
            out.writeObject(studentCode + ";" + qCode);
            out.flush();

            // 2. Nhan doi tuong TCP.Laptop
            Laptop laptop = (Laptop) in.readObject();
            System.out.println("Nhan duoc: " + laptop);

            // 3a. Doi nguoc tu dau tien va tu cuoi cung trong name
            String[] words = laptop.getName().trim().split("\\s+");
            if (words.length >= 2) {
                String tmp = words[0];
                words[0] = words[words.length - 1];
                words[words.length - 1] = tmp;
            }
            laptop.setName(String.join(" ", words));

            // 3b. Dao nguoc chu so cua quantity
            String revQty = new StringBuilder(String.valueOf(laptop.getQuantity())).reverse().toString();
            laptop.setQuantity(Integer.parseInt(revQty));

            // Gui lai doi tuong da sua
            System.out.println("Gui di: " + laptop);
            out.writeObject(laptop);
            out.flush();
        }
    }
}
