
import java.util.*;
import ptit.dblab.judge.network.server.soap.*;

public class WS_TimSoLonNhat {
    public static void main(String[] args) throws Exception {
        String studentCode = "B23DCCN924"; // TODO: Thay bang MSV cua ban
        String qCode = "ZbptB9Wt";

        // 1. Ket noi toi DataService (http://36.50.135.242:2221/DataService?wsdl)
        DataService service = new DataService();
        SoapDataService port = service.getSoapDataServicePort();

        // a. Goi getData nhan List<Integer>
        List<Integer> data = port.getData(studentCode, qCode);
        System.out.println("Nhan duoc: " + data);

        // b. Tim so lon nhat co the tao duoc khi ghep cac so
        List<String> list = new ArrayList<>();
        for (Integer x : data) {
            list.add(String.valueOf(x));
        }

        list.sort((a, b) -> (b + a).compareTo(a + b));

        StringBuilder sb = new StringBuilder();
        if (!list.isEmpty() && list.get(0).equals("0")) {
            sb.append("0");
        } else {
            for (String s : list) {
                sb.append(s);
            }
        }
        String result = sb.toString();
        System.out.println("Ket qua gui di: " + result);

        // c. Gui ket qua len server
        port.submitDataString(studentCode, qCode, result);
        System.out.println("Da gui thanh cong!");
    }
}
