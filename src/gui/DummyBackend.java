import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// =============================================================================
// TEMPORARY DUMMY BACKEND (Role 1 / Role 2 placeholders)
// Role 3 does not own the model/service/util classes. This file only defines
// minimal package-private stand-ins so MainDashboardFrame, LoginFrame, Main
// and CheckInPanel compile and can be demoed before Role 1 and Role 2 push
// their real classes.
//
// DELETE THIS WHOLE FILE at Sync Point 1 when the real classes are merged.
// =============================================================================

class DuplicateTrackingException extends Exception {
    DuplicateTrackingException(String msg) {
        super(msg);
    }
}

class InvalidInputException extends Exception {
    InvalidInputException(String msg) {
        super(msg);
    }
}

enum ParcelStatus {
    STORED, COLLECTED, OVERDUE
}

class Staff {
    private String id;
    private String name;
    private String password;

    Staff(String id, String name, String password) {
        this.id = id;
        this.name = name;
        this.password = password;
    }

    String getId() {
        return id;
    }

    String getName() {
        return name;
    }

    boolean login(String password) {
        return this.password.equals(password);
    }

    void logout() {
        // dummy: nothing to clear
    }
}

class Resident {
    private String id;
    private String name;
    private String block;
    private String unitNumber;

    Resident(String id, String name, String block, String unitNumber) {
        this.id = id;
        this.name = name;
        this.block = block;
        this.unitNumber = unitNumber;
    }

    String getId() {
        return id;
    }

    String getName() {
        return name;
    }

    String getBlock() {
        return block;
    }

    String getUnitNumber() {
        return unitNumber;
    }
}

class ShelfSlot {
    private String slotId;
    private String location;
    private boolean occupied;

    ShelfSlot(String slotId, String location) {
        this.slotId = slotId;
        this.location = location;
    }

    String getSlotId() {
        return slotId;
    }

    String getLocation() {
        return location;
    }

    boolean isOccupied() {
        return occupied;
    }

    void occupy() {
        occupied = true;
    }

    void free() {
        occupied = false;
    }
}

class Parcel {
    private String trackingNumber;
    private String courierName;
    private Resident recipient;
    private LocalDateTime arrivalTime;
    private ParcelStatus status;
    private ShelfSlot slot;
    private Staff handledBy;

    Parcel(String trackingNumber, String courierName, Resident recipient, LocalDateTime arrivalTime) {
        this.trackingNumber = trackingNumber;
        this.courierName = courierName;
        this.recipient = recipient;
        this.arrivalTime = arrivalTime;
        this.status = ParcelStatus.STORED;
    }

    String getTrackingNumber() {
        return trackingNumber;
    }

    String getCourierName() {
        return courierName;
    }

    Resident getRecipient() {
        return recipient;
    }

    LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    ParcelStatus getStatus() {
        return status;
    }

    void setStatus(ParcelStatus status) {
        this.status = status;
    }

    ShelfSlot getSlot() {
        return slot;
    }

    void setSlot(ShelfSlot slot) {
        this.slot = slot;
    }

    Staff getHandledBy() {
        return handledBy;
    }

    void setHandledBy(Staff handledBy) {
        this.handledBy = handledBy;
    }
}

class ParcelManager {
    private List<Parcel> parcels = new ArrayList<>();
    private List<Resident> residents = new ArrayList<>();
    private List<ShelfSlot> slots = new ArrayList<>();
    private List<Staff> staffList = new ArrayList<>();

    ParcelManager() {
        // Temporary seed data matching data/*.csv so the GUI can be demoed
        staffList.add(new Staff("ST001", "Ahmad Zaki", "pass123"));
        staffList.add(new Staff("ST002", "Nurul Huda", "admin456"));

        residents.add(new Resident("R001", "Fazikri Afendi", "A", "01-05"));
        residents.add(new Resident("R002", "Mohamed Fauzan", "A", "02-10"));
        residents.add(new Resident("R003", "Hairell Hanafi", "B", "03-02"));
        residents.add(new Resident("R004", "Muhammad Iman", "B", "05-12"));
        residents.add(new Resident("R005", "Mei Mei", "C", "04-08"));

        slots.add(new ShelfSlot("S-A1", "Rack A - Row 1"));
        slots.add(new ShelfSlot("S-A2", "Rack A - Row 2"));
        slots.add(new ShelfSlot("S-A3", "Rack A - Row 3"));
        slots.add(new ShelfSlot("S-A4", "Rack A - Row 4"));
        slots.add(new ShelfSlot("S-B1", "Rack B - Row 1"));
        slots.add(new ShelfSlot("S-B2", "Rack B - Row 2"));
        slots.add(new ShelfSlot("S-B3", "Rack B - Row 3"));
        slots.add(new ShelfSlot("S-B4", "Rack B - Row 4"));
    }

    Staff authenticateStaff(String staffId, String password) {
        for (Staff staff : staffList) {
            if (staff.getId().equals(staffId) && staff.login(password)) {
                return staff;
            }
        }
        return null;
    }

    List<Resident> getResidents() {
        return residents;
    }

    List<ShelfSlot> getSlots() {
        return slots;
    }

    List<Parcel> getParcels() {
        return parcels;
    }

    void registerParcel(Parcel parcel, Staff staff) throws DuplicateTrackingException, InvalidInputException {
        if (parcel == null
                || parcel.getTrackingNumber() == null || parcel.getTrackingNumber().trim().isEmpty()
                || parcel.getRecipient() == null
                || parcel.getArrivalTime() == null) {
            throw new InvalidInputException("Parcel data is incomplete.");
        }

        for (Parcel existing : parcels) {
            if (existing.getTrackingNumber().equalsIgnoreCase(parcel.getTrackingNumber())) {
                throw new DuplicateTrackingException("Tracking number already exists: " + parcel.getTrackingNumber());
            }
        }

        if (parcel.getSlot() != null) {
            if (parcel.getSlot().isOccupied()) {
                throw new InvalidInputException("Selected slot is already occupied: " + parcel.getSlot().getSlotId());
            }
            parcel.getSlot().occupy();
        } else {
            ShelfSlot freeSlot = null;
            for (ShelfSlot slot : slots) {
                if (!slot.isOccupied()) {
                    freeSlot = slot;
                    break;
                }
            }
            if (freeSlot == null) {
                throw new InvalidInputException("No free shelf slot available.");
            }
            freeSlot.occupy();
            parcel.setSlot(freeSlot);
        }

        parcel.setStatus(ParcelStatus.STORED);
        parcel.setHandledBy(staff);
        parcels.add(parcel);
    }
}

class FileHandler {
    private String dataFolder;

    FileHandler(String dataFolder) {
        this.dataFolder = dataFolder;
    }

    void saveAll(ParcelManager manager) {
        System.out.println("Temporary FileHandler: saveAll() called for folder '" + dataFolder + "'");
    }

    void loadAll(ParcelManager manager) {
        System.out.println("Temporary FileHandler: loadAll() called for folder '" + dataFolder + "'");
    }
}
