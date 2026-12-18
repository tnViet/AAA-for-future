import RMI.ObjectService;
import RMI.TicketSla;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class RMI_TicketSla {
    public static void main(String[] args) throws Exception {
        String host = "36.50.135.242";
        int port = 1099;
        String studentCode = "B21DCCN001"; // TODO: Thay bang MSV cua ban
        String qCode = "R3vp8keo";

        // 1. Ket noi RMI Registry va lookup RMIObjectService
        Registry registry = LocateRegistry.getRegistry(host, port);
        ObjectService sv = (ObjectService) registry.lookup("RMIObjectService");

        // b. Nhan doi tuong RMI.TicketSla
        TicketSla ticket = (TicketSla) sv.requestObject(studentCode, qCode);
        System.out.println("Nhan duoc: " + ticket);

        // c. Tinh breached va action
        String priority = ticket.getPriority() == null ? "" : ticket.getPriority().trim().toUpperCase();
        int hours = ticket.getOpenedHoursAgo();

        boolean breached = false;
        switch (priority) {
            case "CRITICAL":
                breached = hours > 2;
                break;
            case "HIGH":
                breached = hours > 8;
                break;
            case "MEDIUM":
                breached = hours > 24;
                break;
            case "LOW":
                breached = hours > 72;
                break;
            default:
                breached = false;
                break;
        }

        String action;
        if (!breached) {
            action = "MONITOR";
        } else if ("CRITICAL".equals(priority) || hours > 96) {
            action = "ESCALATE_L2";
        } else {
            action = "ESCALATE_L1";
        }

        ticket.setBreached(breached);
        ticket.setAction(action);

        // d. Gui lai doi tuong da cap nhat
        System.out.println("Gui di: " + ticket);
        sv.submitObject(studentCode, qCode, ticket);
    }
}
