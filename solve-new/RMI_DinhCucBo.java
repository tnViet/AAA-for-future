import RMI.DataService;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.*;

public class RMI_DinhCucBo {
    public static void main(String[] args) throws Exception {
        String host = "36.50.135.242";
        int port = 1099;
        String studentCode = "B21DCCN001"; // TODO: Thay bang MSV cua ban
        String qCode = "9MonPapf";

        // 1. Ket noi RMI Registry va lookup RMIDataService
        Registry registry = LocateRegistry.getRegistry(host, port);
        DataService sv = (DataService) registry.lookup("RMIDataService");

        // b. Nhan du lieu mang so nguyen (ho tro ca int[], Integer[], List<Integer>, String)
        Object raw = sv.requestData(studentCode, qCode);
        System.out.println("Nhan duoc: " + (raw instanceof int[] ? Arrays.toString((int[]) raw) : raw));

        List<Integer> nums = new ArrayList<>();
        if (raw instanceof int[]) {
            for (int x : (int[]) raw) nums.add(x);
        } else if (raw instanceof Integer[]) {
            nums.addAll(Arrays.asList((Integer[]) raw));
        } else if (raw instanceof List<?>) {
            for (Object o : (List<?>) raw) nums.add(((Number) o).intValue());
        } else if (raw instanceof String) {
            String cleaned = ((String) raw).replaceAll("[\\[\\]\\s]", "");
            if (!cleaned.isEmpty()) {
                for (String part : cleaned.split("[,;]+")) {
                    nums.add(Integer.parseInt(part));
                }
            }
        }

        // c. Tim vi tri (chi so bat dau tu 1) cac dinh cuc bo
        List<Integer> peaks = new ArrayList<>();
        int n = nums.size();
        if (n == 1) {
            peaks.add(1);
        } else if (n >= 2) {
            for (int i = 0; i < n; i++) {
                boolean leftOk = (i == 0) || (nums.get(i) > nums.get(i - 1));
                boolean rightOk = (i == n - 1) || (nums.get(i) > nums.get(i + 1));
                if (leftOk && rightOk) {
                    peaks.add(i + 1);
                }
            }
        }

        // d. Gui List<Integer> ket qua len server
        System.out.println("Gui di: " + peaks);
        sv.submitData(studentCode, qCode, peaks);
    }
}
