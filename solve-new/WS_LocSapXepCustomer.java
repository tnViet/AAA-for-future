import java.util.*;
import ptit.dblab.judge.network.server.soap.Customer;
import ptit.dblab.judge.network.server.soap.ObjectService;
import ptit.dblab.judge.network.server.soap.SoapObjectService;

public class WS_LocSapXepCustomer {
    public static void main(String[] args) throws Exception {
        String studentCode = "B21DCCN001"; // TODO: Thay bang MSV cua ban
        String qCode = "3if1ssiU";

        // 1. Ket noi ObjectService (http://36.50.135.242:2221/ObjectService?wsdl)
        ObjectService service = new ObjectService();
        SoapObjectService port = service.getSoapObjectServicePort();

        // b. Nhan danh sach Customer
        List<Customer> customers = port.requestListCustomer(studentCode, qCode);
        System.out.println("Nhan duoc: " + customers.size() + " khach hang");

        // c. Loc purchaseCount >= 6 && totalSpent >= 4000
        List<Customer> result = new ArrayList<>();
        for (Customer c : customers) {
            if (c.getPurchaseCount() >= 6 && c.getTotalSpent() >= 4000) {
                result.add(c);
            }
        }

        // Sap xep giam dan theo totalSpent; bang nhau thi tang dan theo customerId
        result.sort((a, b) -> {
            int cmp = Double.compare(b.getTotalSpent(), a.getTotalSpent());
            if (cmp != 0) return cmp;
            String idA = a.getCustomerId() == null ? "" : a.getCustomerId();
            String idB = b.getCustomerId() == null ? "" : b.getCustomerId();
            return idA.compareTo(idB);
        });

        // d. Gui ket qua len server
        System.out.println("Gui di: " + result.size() + " khach hang");
        port.submitListCustomer(studentCode, qCode, result);
    }
}
