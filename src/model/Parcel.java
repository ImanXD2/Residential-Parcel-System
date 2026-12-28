package model;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Represents a parcel tracked by the system.
 */
public class Parcel {
    private static final long OVERDUE_MONTHS = 3;

    private String trackingNumber;
    private String courierName;
    private Resident recipient;
    private LocalDateTime arrivalTime;
    private LocalDateTime collectionTime;
    private ParcelStatus status;
    private ShelfSlot slot;
    private Staff handledBy;
    private String collectorName;
    private String collectorContact;

    /**
     * Creates a parcel and sets its arrival time to the current time.
     */
    public Parcel(String trackingNumber, String courierName, Resident recipient, ShelfSlot slot, Staff handledBy) {
        this(trackingNumber, courierName, recipient, LocalDateTime.now(), null,
                ParcelStatus.STORED, slot, handledBy, "", "");
    }

    /**
     * Creates a parcel with a specified arrival time before slot/staff assignment.
     */
    public Parcel(String trackingNumber, String courierName, Resident recipient, LocalDateTime arrivalTime) {
        this(trackingNumber, courierName, recipient, arrivalTime, null,
                ParcelStatus.STORED, null, null, "", "");
    }

    /**
     * Creates a parcel from stored parcel data.
     */
    public Parcel(String trackingNumber, String courierName, Resident recipient,
                  LocalDateTime arrivalTime, LocalDateTime collectionTime,
                  ParcelStatus status, ShelfSlot slot, Staff handledBy,
                  String collectorName, String collectorContact) {
        this.trackingNumber = trackingNumber;
        this.courierName = courierName;
        this.recipient = recipient;
        this.arrivalTime = arrivalTime;
        this.collectionTime = collectionTime;
        this.status = status;
        this.slot = slot;
        this.handledBy = handledBy;
        this.collectorName = collectorName;
        this.collectorContact = collectorContact;
    }

    /**
     * Returns the number of days the parcel has been in storage.
     */
    public long getStorageDays() {
        if (arrivalTime == null) {
            return 0;
        }
        LocalDateTime endTime = (collectionTime != null) ? collectionTime : LocalDateTime.now();
        return ChronoUnit.DAYS.between(arrivalTime, endTime);
    }

    /**
     * Checks whether an uncollected parcel is overdue.
     */
    public boolean isOverdue() {
        if (status == ParcelStatus.COLLECTED || arrivalTime == null) {
            return false;
        }
        return LocalDateTime.now().isAfter(arrivalTime.plusMonths(OVERDUE_MONTHS));
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public String getCourierName() {
        return courierName;
    }

    public Resident getRecipient() {
        return recipient;
    }

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    public LocalDateTime getCollectionTime() {
        return collectionTime;
    }

    public ParcelStatus getStatus() {
        return status;
    }

    public ShelfSlot getSlot() {
        return slot;
    }

    public Staff getHandledBy() {
        return handledBy;
    }

    public String getCollectorName() {
        return collectorName;
    }

    public String getCollectorContact() {
        return collectorContact;
    }

    public void setCollectionTime(LocalDateTime collectionTime) {
        this.collectionTime = collectionTime;
    }

    public void setStatus(ParcelStatus status) {
        this.status = status;
    }

    public void setSlot(ShelfSlot slot) {
        this.slot = slot;
    }

    public void setHandledBy(Staff handledBy) {
        this.handledBy = handledBy;
    }

    public void setCollectorName(String collectorName) {
        this.collectorName = collectorName;
    }

    public void setCollectorContact(String collectorContact) {
        this.collectorContact = collectorContact;
    }
}
