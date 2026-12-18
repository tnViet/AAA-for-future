import java.util.*;
import ptit.dblab.judge.network.server.soap.CharacterService;
import ptit.dblab.judge.network.server.soap.SoapCharacterService;

public class WS_CheLogSapXep {

    private static int levelRank(String line) {
        String s = line.trim().toUpperCase();
        if (s.startsWith("ERROR")) return 0;
        if (s.startsWith("WARN")) return 1;
        if (s.startsWith("INFO")) return 2;
        return 3;
    }

    private static String maskLine(String line) {
        String res = line;
        // Che theo dang key=value (email=..., phone=..., token=...)
        res = res.replaceAll("(?i)(email=)[^\\s,;]+", "$1[EMAIL]");
        res = res.replaceAll("(?i)(phone=)[^\\s,;]+", "$1[PHONE]");
        res = res.replaceAll("(?i)(token=)[^\\s,;]+", "$1[TOKEN]");
        // Che them neu co email dung doc lap khong co tien to email=
        res = res.replaceAll("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}", "[EMAIL]");
        return res;
    }

    public static void main(String[] args) throws Exception {
        String studentCode = "B21DCCN001"; // TODO: Thay bang MSV cua ban
        String qCode = "cTaiU28Y";

        // 1. Ket noi CharacterService (http://36.50.135.242:2221/CharacterService?wsdl)
        CharacterService service = new CharacterService();
        SoapCharacterService port = service.getSoapCharacterServicePort();

        // b. Nhan danh sach chuoi log
        List<String> logs = port.requestStringArray(studentCode, qCode);
        System.out.println("Nhan duoc: " + logs);

        // c. Che email, phone, token trong tung dong
        List<String> masked = new ArrayList<>();
        for (String line : logs) {
            masked.add(maskLine(line));
        }

        // Sap xep on dinh theo muc ERROR -> WARN -> INFO
        masked.sort(Comparator.comparingInt(WS_CheLogSapXep::levelRank));

        // d. Gui danh sach da xu ly len server
        // Luu y: Kiem tra lai ten ham submitStringArray / submitCharacterStringArray trong SoapCharacterService
        System.out.println("Gui di: " + masked);
        port.submitStringArray(studentCode, qCode, masked);
    }
}
