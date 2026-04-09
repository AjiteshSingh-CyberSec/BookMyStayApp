import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import java.util.Scanner;
import java.util.Set;

class Reservation {
    String guestName;
    String roomType;

    public Reservation(String guestName, String roomType) {
        this.guestName = guestName;
        this.roomType = roomType;
    }
}

class RoomInventory {
    private Map<String, Integer> availableRooms;

    public RoomInventory() {
        availableRooms = new HashMap<>();
        availableRooms.put("Single", 5);
        availableRooms.put("Suite", 2);
        availableRooms.put("Double", 3);
    }

    public boolean isAvailable(String roomType) {
        return availableRooms.getOrDefault(roomType, 0) > 0;
    }

    public void decrementInventory(String roomType) {
        if (isAvailable(roomType)) {
            availableRooms.put(roomType, availableRooms.get(roomType) - 1);
        }
    }
}

class RoomAllocationService {

    private Set<String> allocatedRoomIds;
    private Map<String, Set<String>> assignedRoomsByType;

    public RoomAllocationService() {
        this.allocatedRoomIds = new HashSet<>();
        this.assignedRoomsByType = new HashMap<>();
    }

    public void allocateRoom(Reservation reservation, RoomInventory inventory) {
        if (inventory.isAvailable(reservation.roomType)) {
            String roomId = generateRoomId(reservation.roomType);

            allocatedRoomIds.add(roomId);
            assignedRoomsByType.computeIfAbsent(reservation.roomType, k -> new HashSet<>()).add(roomId);

            inventory.decrementInventory(reservation.roomType);

            System.out.println("Booking confirmed for Guest: " + reservation.guestName + ", Room ID: " + roomId);
        }
    }

    private String generateRoomId(String roomType) {
        int count = assignedRoomsByType.getOrDefault(roomType, new HashSet<>()).size() + 1;
        String newRoomId = roomType + "-" + count;

        while (allocatedRoomIds.contains(newRoomId)) {
            count++;
            newRoomId = roomType + "-" + count;
        }

        return newRoomId;
    }
}

public class BookMyStayApp {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Queue<Reservation> bookingQueue = new LinkedList<>();
        RoomInventory inventory = new RoomInventory();
        RoomAllocationService allocationService = new RoomAllocationService();

        while (scanner.hasNextLine()) {
            String guestName = scanner.nextLine().trim();
            if (guestName.equalsIgnoreCase("done") || guestName.isEmpty()) {
                break;
            }

            if (scanner.hasNextLine()) {
                String roomType = scanner.nextLine().trim();
                bookingQueue.add(new Reservation(guestName, roomType));
            }
        }

        System.out.println("Room Allocation Processing");

        while (!bookingQueue.isEmpty()) {
            Reservation currentRequest = bookingQueue.poll();
            allocationService.allocateRoom(currentRequest, inventory);
        }

        scanner.close();
    }
}