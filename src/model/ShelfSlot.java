package model;

/**
 * Represents a storage shelf slot.
 */
public class ShelfSlot {
    private String slotId;
    private String location;
    private boolean occupied;

    public ShelfSlot(String slotId, String location) {
        this(slotId, location, false);
    }

    public ShelfSlot(String slotId, String location, boolean occupied) {
        this.slotId = slotId;
        this.location = location;
        this.occupied = occupied;
    }

    public void occupy() {
        this.occupied = true;
    }

    public void free() {
        this.occupied = false;
    }

    public String getSlotId() {
        return slotId;
    }

    public String getLocation() {
        return location;
    }

    public boolean isOccupied() {
        return occupied;
    }

    @Override
    public String toString() {
        String state = occupied ? "Occupied" : "Available";
        return slotId + " (" + location + ") - " + state;
    }
}
