import RMI.DataService;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.*;

public class RMI_ThongKeP95 {
    public static void main(String[] args) throws Exception {
        String host = "36.50.135.242";
        int port = 1099;
        String studentCode = "B21DCCN001"; // TODO: Thay bang MSV cua ban
        String qCode = "uRP76T6E";

        // 1. Ket noi RMI Registry va lookup RMIDataService
        Registry registry = LocateRegistry.getRegistry(host, port);
        DataService sv = (DataService) registry.lookup("RMIDataService");

        // b. Nhan chuoi CSV cac so thuc
        String raw = (String) sv.requestData(studentCode, qCode);
        System.out.println("Nhan duoc: " + raw);

        String[] parts = raw.trim().split("\\s*,\\s*");
        List<Double> nums = new ArrayList<>();
        for (String p : parts) {
            if (!p.isEmpty()) {
                nums.add(Double.parseDouble(p));
            }
        }

        // c. Tinh average, stddev (toan bo day - population stddev), p95
        int n = nums.size();
        double sum = 0.0;
        for (double x : nums) {
            sum += x;
        }
        double avg = sum / n;

        double sqDiffSum = 0.0;
        for (double x : nums) {
            double d = x - avg;
            sqDiffSum += d * d;
        }
        double stddev = Math.sqrt(sqDiffSum / n);

        Collections.sort(nums);
        int idx = (int) Math.ceil(n * 0.95) - 1;
        idx = Math.max(0, Math.min(n - 1, idx));
        double p95 = nums.get(idx);

        // d. Dinh dang average=<avg>;stddev=<stddev>;p95=<p95> (dung Locale.US de giu dau cham)
        String result = String.format(Locale.US, "average=%.2f;stddev=%.2f;p95=%.2f", avg, stddev, p95);
        System.out.println("Gui di: " + result);
        sv.submitData(studentCode, qCode, result);
    }
}
