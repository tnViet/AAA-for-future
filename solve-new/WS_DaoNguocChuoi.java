import ptit.dblab.judge.network.server.soap.CharacterService;
import ptit.dblab.judge.network.server.soap.SoapCharacterService;

public class WS_DaoNguocChuoi {
    public static void main(String[] args) throws Exception {
        String studentCode = "B21DCCN001"; // TODO: Thay bang MSV cua ban
        String qCode = "ffd3JxQz";

        // 1. Ket noi CharacterService (http://36.50.135.242:2221/CharacterService?wsdl)
        // Luu y: Can tao Web Service Client cho CharacterService?wsdl truoc khi chay
        CharacterService service = new CharacterService();
        SoapCharacterService port = service.getSoapCharacterServicePort();

        // 2. Goi requestString nhan chuoi ky tu
        String input = port.requestString(studentCode, qCode);
        System.out.println("Nhan duoc: " + input);

        // 3. Dao nguoc toan bo chuoi
        String reversed = new StringBuilder(input).reverse().toString();
        System.out.println("Gui di: " + reversed);

        // 4. Goi submitString (neu WSDL sinh ra ten khac nhu submitCharacterString thi doi ten ham theo goi y IDE)
        String status = port.submitString(studentCode, qCode, reversed);
        System.out.println("Trang thai server: " + status);
    }
}
