import java.util.*;
import ptit.dblab.judge.network.server.soap.DataService;
import ptit.dblab.judge.network.server.soap.SoapDataService;

public class WS_NguyenToChecksum {

    private static boolean isPrime(int n) {
        if (n < 2) return false;
        if (n == 2) return true;
        if (n % 2 == 0) return false;
        for (int i = 3; (long) i * i <= n; i += 2) {
            if (n % i == 0) return false;
        }
        return true;
    }

    public static void main(String[] args) throws Exception {
        String studentCode = "B21DCCN001"; // TODO: Thay bang MSV cua ban
        String qCode = "8FfAF1xA";

        // 1. Ket noi DataService (http://36.50.135.242:2221/DataService?wsdl)
        DataService service = new DataService();
        SoapDataService port = service.getSoapDataServicePort();

        // b. Nhan List<Integer>
        List<Integer> data = port.getData(studentCode, qCode);
        System.out.println("Nhan duoc: " + data);

        // c. Dem so nguyen to va tinh checksum = sum((i + 1) * value[i]) mod 100000
        int primeCount = 0;
        long sum = 0;
        for (int i = 0; i < data.size(); i++) {
            int val = data.get(i);
            if (isPrime(val)) {
                primeCount++;
            }
            sum += (long) (i + 1) * val;
        }
        long checksum = ((sum % 100000) + 100000) % 100000;

        // d. Gui primeCount=<n>;checksum=<m>
        String result = "primeCount=" + primeCount + ";checksum=" + checksum;
        System.out.println("Gui di: " + result);
        port.submitDataString(studentCode, qCode, result);
    }
}
