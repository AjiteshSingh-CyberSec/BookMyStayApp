import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

class AddOnService {
    private String serviceName;
    private double cost;

    public AddOnService(String serviceName, double cost) {
        this.serviceName = serviceName;
        this.cost = cost;
    }

    public String getServiceName() {
        return serviceName;
    }

    public double getCost() {
        return cost;
    }
}

class AddOnServiceManager {
    private Map<String, List<AddOnService>> servicesByReservation;

    public AddOnServiceManager() {
        servicesByReservation = new HashMap<>();
    }

    public void addService(String reservationId, AddOnService service) {
        servicesByReservation.computeIfAbsent(reservationId, k -> new ArrayList<>()).add(service);
    }

    public double calculateTotalServiceCost(String reservationId) {
        double totalCost = 0.0;
        List<AddOnService> services = servicesByReservation.get(reservationId);

        if (services != null) {
            for (AddOnService service : services) {
                totalCost += service.getCost();
            }
        }
        return totalCost;
    }

    public void printReservationServices(String reservationId) {
        List<AddOnService> services = servicesByReservation.get(reservationId);

        System.out.println("\n--- Invoice for Reservation: " + reservationId + " ---");
        if (services != null && !services.isEmpty()) {
            for (AddOnService service : services) {
                System.out.println("- " + service.getServiceName() + ": $" + service.getCost());
            }
            System.out.println("Total Add-On Cost: $" + calculateTotalServiceCost(reservationId));
        } else {
            System.out.println("No add-on services selected.");
        }
        System.out.println("-----------------------------------\n");
    }
}

public class BookMyStayApp {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        AddOnServiceManager serviceManager = new AddOnServiceManager();

        Map<String, AddOnService> catalog = new HashMap<>();
        catalog.put("Breakfast", new AddOnService("Breakfast", 15.0));
        catalog.put("Spa", new AddOnService("Spa", 50.0));
        catalog.put("Airport Pickup", new AddOnService("Airport Pickup", 35.0));

        System.out.println("Available Services: Breakfast ($15), Spa ($50), Airport Pickup ($35)");

        while (true) {
            System.out.print("Enter Reservation ID (or type 'done' to exit): ");
            if (!scanner.hasNextLine()) break;

            String reservationId = scanner.nextLine().trim();
            if (reservationId.equalsIgnoreCase("done") || reservationId.isEmpty()) {
                break;
            }

            while (true) {
                System.out.print("Enter Add-On Service Name (or type 'next' to finish this reservation): ");
                String serviceInput = scanner.nextLine().trim();

                if (serviceInput.equalsIgnoreCase("next")) {
                    break;
                }

                AddOnService selectedService = null;
                for (String key : catalog.keySet()) {
                    if (key.equalsIgnoreCase(serviceInput)) {
                        selectedService = catalog.get(key);
                        break;
                    }
                }

                if (selectedService != null) {
                    serviceManager.addService(reservationId, selectedService);
                    System.out.println("Added " + selectedService.getServiceName() + " to " + reservationId);
                } else {
                    System.out.println("Invalid service. Please choose from: Breakfast, Spa, Airport Pickup.");
                }
            }

            serviceManager.printReservationServices(reservationId);
        }

        scanner.close();
    }
}