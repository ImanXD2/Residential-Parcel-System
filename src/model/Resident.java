package model;

/**
 * Represents a resident who receives parcels.
 */
public class Resident extends Person {
    private String block;
    private String unitNumber;

    public Resident(String userId, String name, String phoneNumber, String block, String unitNumber) {
        super(userId, name, phoneNumber);
        this.block = block;
        this.unitNumber = unitNumber;
    }

    public String getBlock() {
        return block;
    }

    public String getUnitNumber() {
        return unitNumber;
    }

    public void setBlock(String block) {
        this.block = block;
    }

    public void setUnitNumber(String unitNumber) {
        this.unitNumber = unitNumber;
    }

    @Override
    public String toString() {
        return id + " - " + name + " (Block " + block + ", " + unitNumber + ")";
    }
}
