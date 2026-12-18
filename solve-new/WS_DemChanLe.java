import java.util.*;
import ptit.dblab.judge.network.server.soap.DataService;
import ptit.dblab.judge.network.server.soap.SoapDataService;

public class WS_DemChanLe {
    public static void main(String[] args) throws Exception {
        String studentCode = "B21DCCN001"; // TODO: Thay bang MSV cua ban
        String qCode = "VVCmkdje";

        // 1. Ket noi DataService (http://36.50.135.242:2221/DataService?wsdl)
        DataService service = new DataService();
        SoapDataService port = service.getSoapDataServicePort();

        // b. Nhan List<Integer>
        List<Integer> data = port.getData(studentCode, qCode);
        System.out.println("Nhan duoc: " + data);

        // c. Dem so chan va so le
        int evenCount = 0;
        int oddCount = 0;
        for (int x : data) {
            if (x % 2 == 0) {
                evenCount++;
            } else {
                oddCount++;
            }
        }

        // d. Gui List<String> gom EVEN=<n> va ODD=<m>
        List<String> result = Arrays.asList("EVEN=" + evenCount, "ODD=" + oddCount);
        System.out.println("Gui di: " + result);
        port.submitDataStringArray(studentCode, qCode, result);
    }
}
