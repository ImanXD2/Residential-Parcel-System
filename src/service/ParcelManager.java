package service;

import model.*;
import exception.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ParcelManager {
    private List<Parcel> parcels = new ArrayList<>();
    private List<Resident> residents = new ArrayList<>();
    private List<ShelfSlot> slots = new ArrayList<>();
    private List<Staff> staffList = new ArrayList<>();

    public ParcelManager() {
        seedDummyData();
    }

    // temporary : sample staff staff, residents, shelf slots n parcels
    private void seedDummyData() {
        // Sample staff (data/staff.csv)
        Staff st001 = new Staff("ST001", "Ahmad Zaki", "012-3456789", "pass123");
        Staff st002 = new Staff("ST002", "Nurul Huda", "013-9876543", "admin456");
        staffList.add(st001);
        staffList.add(st002);

        // Sample residents (data/residents.csv)
        Resident r001 = new Resident("R001", "Fazikri Afendi", "011-2233445", "A", "01-05");
        Resident r002 = new Resident("R002", "Mohamed Fauzan", "012-3344556", "A", "02-10");
        Resident r003 = new Resident("R003", "Hairell Hanafi", "013-4455667", "B", "03-02");
        Resident r004 = new Resident("R004", "Muhammad Iman", "014-5566778", "B", "05-12");
        Resident r005 = new Resident("R005", "Mei Mei", "016-6677889", "C", "04-08");
        residents.add(r001);
        residents.add(r002);
        residents.add(r003);
        residents.add(r004);
        residents.add(r005);
        // Sample shelf slots (data/shelves.csv; S-A1 and S-A2 start occupied)
        ShelfSlot sA1 = new ShelfSlot("S-A1", "Rack A - Row 1", true);
        ShelfSlot sA2 = new ShelfSlot("S-A2", "Rack A - Row 2", true);
        ShelfSlot sA3 = new ShelfSlot("S-A3", "Rack A - Row 3", false);
        ShelfSlot sA4 = new ShelfSlot("S-A4", "Rack A - Row 4", false);
        ShelfSlot sB1 = new ShelfSlot("S-B1", "Rack B - Row 1", false);
        ShelfSlot sB2 = new ShelfSlot("S-B2", "Rack B - Row 2", false);
        ShelfSlot sB3 = new ShelfSlot("S-B3", "Rack B - Row 3", false);
        ShelfSlot sB4 = new ShelfSlot("S-B4", "Rack B - Row 4", false);
        slots.add(sA1);
        slots.add(sA2);
        slots.add(sA3);
        slots.add(sA4);
        slots.add(sB1);
        slots.add(sB2);
        slots.add(sB3);
        slots.add(sB4);
        // Sample parcels (data/parcels.csv so duplicate tracking checks work
        // immediately)
        parcels.add(new Parcel(
                "TRK1001", "J&T Express", r001,
                LocalDateTime.parse("2026-12-06T14:30:00"), null,
                ParcelStatus.STORED, sA1, st001, "", ""));
        parcels.add(new Parcel(
                "TRK1002", "PosLaju", r002,
                LocalDateTime.parse("2026-11-25T10:15:00"), null,
                ParcelStatus.OVERDUE, sA2, st001, "", ""));
        parcels.add(new Parcel(
                "TRK1003", "Shopee Express", r003,
                LocalDateTime.parse("2026-12-01T09:00:00"),
                LocalDateTime.parse("2026-12-02T17:20:00"),
                ParcelStatus.COLLECTED, sB1, st002, "Hairell Hanafi", "013-4455667"));
    }

    /**
     * Verifies staff credentials and returns the matching Staff object, or null if
     * invalid.
     */
    public Staff authenticateStaff(String staffId, String password) {
        if (staffId == null || password == null) {
            return null;
        }
        String trimmedId = staffId.trim();
        for (Staff staff : staffList) {
            if (staff.getId().equalsIgnoreCase(trimmedId) && staff.login(password)) {
                return staff;
            }
        }
        return null;
    }

    /**
     * Validates and registers a new incoming parcel, assigning a shelf slot if
     * needed.
     */
    public void registerParcel(Parcel parcel, Staff staff)
            throws DuplicateTrackingException, InvalidInputException {
        if (parcel == null
                || parcel.getTrackingNumber() == null || parcel.getTrackingNumber().trim().isEmpty()
                || parcel.getCourierName() == null || parcel.getCourierName().trim().isEmpty()
                || parcel.getRecipient() == null
                || parcel.getArrivalTime() == null) {
            throw new InvalidInputException("Parcel data is incomplete.");
        }
        // Prevent duplicate tracking numbers
        for (Parcel existing : parcels) {
            if (existing.getTrackingNumber().equalsIgnoreCase(parcel.getTrackingNumber().trim())) {
                throw new DuplicateTrackingException(
                        "Tracking number already exists: " + parcel.getTrackingNumber());
            }
        }
        // Assign shelf slot: check manual choice or auto-pick first available slot
        if (parcel.getSlot() != null) {
            if (parcel.getSlot().isOccupied()) {
                throw new InvalidInputException(
                        "Selected slot is already occupied: " + parcel.getSlot().getSlotId());
            }
            parcel.getSlot().occupy();
        } else {
            ShelfSlot freeSlot = assignSlot(parcel);
            if (freeSlot == null) {
                throw new InvalidInputException("No free shelf slot available.");
            }
        }
        parcel.setStatus(ParcelStatus.STORED);
        parcel.setHandledBy(staff);
        parcels.add(parcel);
    }

    /**
     * Finds the first free shelf slot, marks it occupied, and assigns it to the parcel.
     */
    public ShelfSlot assignSlot(Parcel parcel) {
        for (ShelfSlot slot : slots) {
            if (!slot.isOccupied()) {
                slot.occupy();
                if (parcel != null) {
                    parcel.setSlot(slot);
                }
                return slot;
            }
        }
        return null;
    }

    /**
     * Adds a new resident after checking for missing fields or duplicate user IDs.
     */
    public void addResident(Resident resident) throws InvalidInputException {
        if (resident == null
                || resident.getId() == null || resident.getId().trim().isEmpty()
                || resident.getName() == null || resident.getName().trim().isEmpty()) {
            throw new InvalidInputException("Resident ID and name are required.");
        }
        if (findResidentById(resident.getId()) != null) {
            throw new InvalidInputException("Resident ID already exists: " + resident.getId());
        }
        residents.add(resident);
    }

    /**
     * Finds a resident by user ID (case-insensitive), or returns null.
     */
    public Resident findResidentById(String id) {
        if (id == null) {
            return null;
        }
        String trimmed = id.trim();
        for (Resident resident : residents) {
            if (resident.getId().equalsIgnoreCase(trimmed)) {
                return resident;
            }
        }
        return null;
    }

    /**
     * Finds a staff member by staff ID (case-insensitive), or returns null.
     */
    public Staff findStaffById(String id) {
        if (id == null) {
            return null;
        }
        String trimmed = id.trim();
        for (Staff staff : staffList) {
            if (staff.getId().equalsIgnoreCase(trimmed)) {
                return staff;
            }
        }
        return null;
    }

    /**
     * Finds a shelf slot by slot ID (case-insensitive), or returns null.
     */
    public ShelfSlot findSlotById(String slotId) {
        if (slotId == null) {
            return null;
        }
        String trimmed = slotId.trim();
        for (ShelfSlot slot : slots) {
            if (slot.getSlotId().equalsIgnoreCase(trimmed)) {
                return slot;
            }
        }
        return null;
    }

    /**
     * Searches for a single parcel by exact tracking number.
     */
    public Parcel searchParcel(String trackingNumber) {
        if (trackingNumber == null) {
            return null;
        }
        String trimmed = trackingNumber.trim();
        for (Parcel parcel : parcels) {
            if (parcel.getTrackingNumber().equalsIgnoreCase(trimmed)) {
                return parcel;
            }
        }
        return null;
    }

    /**
     * Searches for parcels belonging to a specific block and optional unit number.
     */
    public List<Parcel> searchParcel(String block, String unitNumber) {
        List<Parcel> results = new ArrayList<>();
        for (Parcel parcel : parcels) {
            Resident r = parcel.getRecipient();
            if (r == null) {
                continue;
            }
            boolean blockMatches = block == null || block.trim().isEmpty()
                    || "ALL".equalsIgnoreCase(block.trim())
                    || r.getBlock().equalsIgnoreCase(block.trim());
            boolean unitMatches = unitNumber == null || unitNumber.trim().isEmpty()
                    || r.getUnitNumber().equalsIgnoreCase(unitNumber.trim());
            if (blockMatches && unitMatches) {
                results.add(parcel);
            }
        }
        return results;
    }

    /**
     * Searches for parcels matching a given status.
     */
    public List<Parcel> searchParcel(ParcelStatus status) {
        List<Parcel> results = new ArrayList<>();
        for (Parcel parcel : parcels) {
            if (status == null || parcel.getStatus() == status) {
                results.add(parcel);
            }
        }
        return results;
    }

    /**
     * Marks a parcel as collected, records collector details, and frees its shelf slot.
     */
    public void collectParcel(String trackingNo, String collectorName, String contact, Staff staff)
            throws InvalidInputException {
        Parcel parcel = searchParcel(trackingNo);
        if (parcel == null) {
            throw new InvalidInputException("Parcel not found: " + trackingNo);
        }
        if (parcel.getStatus() == ParcelStatus.COLLECTED) {
            throw new InvalidInputException("Parcel has already been collected: " + trackingNo);
        }
        if (collectorName == null || collectorName.trim().isEmpty()
                || contact == null || contact.trim().isEmpty()) {
            throw new InvalidInputException("Collector name and contact are required.");
        }

        parcel.setCollectionTime(LocalDateTime.now());
        parcel.setStatus(ParcelStatus.COLLECTED);
        parcel.setCollectorName(collectorName.trim());
        parcel.setCollectorContact(contact.trim());
        if (staff != null) {
            parcel.setHandledBy(staff);
        }
        if (parcel.getSlot() != null) {
            parcel.getSlot().free();
        }
    }

    /**
     * Returns all uncollected parcels that are flagged as overdue.
     */
    public List<Parcel> getOverdueParcels() {
        List<Parcel> results = new ArrayList<>();
        for (Parcel parcel : parcels) {
            if (parcel.getStatus() == ParcelStatus.OVERDUE || parcel.isOverdue()) {
                results.add(parcel);
            }
        }
        return results;
    }

    /**
     * Clears all in-memory lists before loading fresh records from CSV files.
     */
    public void clearAll() {
        parcels.clear();
        residents.clear();
        slots.clear();
        staffList.clear();
    }

    /**
     * Adds a staff record during CSV loading.
     */
    public void addStaff(Staff staff) {
        if (staff != null) {
            staffList.add(staff);
        }
    }

    /**
     * Adds a shelf slot during CSV loading.
     */
    public void addSlot(ShelfSlot slot) {
        if (slot != null) {
            slots.add(slot);
        }
    }

    /**
     * Adds an existing parcel record during CSV loading without altering its status.
     */
    public void addLoadedParcel(Parcel parcel) {
        if (parcel != null) {
            parcels.add(parcel);
        }
    }

    public List<Resident> getResidents() {
        return residents;
    }

    public List<ShelfSlot> getSlots() {
        return slots;
    }

    public List<Parcel> getParcels() {
        return parcels;
    }

    public List<Staff> getStaffList() {
        return staffList;
    }
}
