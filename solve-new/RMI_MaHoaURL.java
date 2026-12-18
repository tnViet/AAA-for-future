import RMI.CharacterService;
import java.net.URI;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class RMI_MaHoaURL {
    public static void main(String[] args) throws Exception {
        String host = "36.50.135.242";
        int port = 1099;
        String studentCode = "B23DCCN924"; // TODO: Thay bang MSV cua ban
        String qCode = "adyM7rhx";

        // 1. Ket noi RMI Registry va lookup RMICharacterService
        Registry registry = LocateRegistry.getRegistry(host, port);
        CharacterService sv = (CharacterService) registry.lookup("RMICharacterService");

        // a. Nhan chuoi tu server
        String s = sv.requestCharacter(studentCode, qCode);
        System.out.println("Nhan duoc: " + s);

        // b. Ma hoa URL theo quy tac phan path cua URI (khac voi URLEncoder.encode)
        String encoded = new URI(null, null, s, null).toASCIIString();
        System.out.println("Gui di: " + encoded);

        // c. Gui ket qua len server
        sv.submitCharacter(studentCode, qCode, encoded);
    }
}
