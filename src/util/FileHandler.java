package util;

import model.*;
import service.ParcelManager;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Handles reading and writing staff, resident, shelf, and parcel CSV files.
 */
public class FileHandler {
    private static final DateTimeFormatter ISO_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    private static final DateTimeFormatter SPACE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private String dataFolder;

    public FileHandler(String dataFolder) {
        this.dataFolder = resolveDataFolder(dataFolder);
    }

    /**
     * Resolves the data folder relative to the project root even if launched from src/ or bin/.
     */
    private String resolveDataFolder(String folder) {
        File direct = new File(folder);
        if (new File("src").isDirectory() && direct.isDirectory()) {
            return direct.getPath();
        }
        File parentFolder = new File("..", folder);
        if (new File("..", "src").isDirectory() && parentFolder.isDirectory()) {
            return parentFolder.getPath();
        }
        return folder;
    }

    /**
     * Loads staff, residents, shelves, and parcels from CSV files into the manager.
     */
    public void loadAll(ParcelManager manager) {
        if (manager == null) {
            return;
        }

        File staffFile = new File(dataFolder, "staff.csv");
        File residentsFile = new File(dataFolder, "residents.csv");
        File shelvesFile = new File(dataFolder, "shelves.csv");
        File parcelsFile = new File(dataFolder, "parcels.csv");

        // Keep seeded fallback if data folder does not have any CSVs yet
        if (!staffFile.exists() && !residentsFile.exists()
                && !shelvesFile.exists() && !parcelsFile.exists()) {
            return;
        }

        manager.clearAll();
        loadStaff(staffFile, manager);
        loadResidents(residentsFile, manager);
        loadShelves(shelvesFile, manager);
        loadParcels(parcelsFile, manager);
    }

    /**
     * Saves all in-memory data back to the CSV files in dataFolder.
     */
    public void saveAll(ParcelManager manager) {
        if (manager == null) {
            return;
        }

        File dir = new File(dataFolder);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        saveStaff(new File(dir, "staff.csv"), manager);
        saveResidents(new File(dir, "residents.csv"), manager);
        saveShelves(new File(dir, "shelves.csv"), manager);
        saveParcels(new File(dir, "parcels.csv"), manager);
    }

    private void loadStaff(File file, ParcelManager manager) {
        if (!file.exists()) {
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (parts.length >= 4) {
                    manager.addStaff(new Staff(
                        parts[0].trim(), parts[1].trim(), parts[2].trim(), parts[3].trim()
                    ));
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading staff.csv: " + e.getMessage());
        }
    }

    private void loadResidents(File file, ParcelManager manager) {
        if (!file.exists()) {
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (parts.length >= 5) {
                    try {
                        manager.addResident(new Resident(
                            parts[0].trim(), parts[1].trim(), parts[2].trim(),
                            parts[3].trim(), parts[4].trim()
                        ));
                    } catch (Exception ignored) {
                        // Skip invalid or duplicate resident rows
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading residents.csv: " + e.getMessage());
        }
    }

    private void loadShelves(File file, ParcelManager manager) {
        if (!file.exists()) {
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (parts.length >= 3) {
                    boolean occupied = Boolean.parseBoolean(parts[2].trim());
                    manager.addSlot(new ShelfSlot(parts[0].trim(), parts[1].trim(), occupied));
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading shelves.csv: " + e.getMessage());
        }
    }

    private void loadParcels(File file, ParcelManager manager) {
        if (!file.exists()) {
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (parts.length < 8) {
                    continue;
                }

                String tracking = parts[0].trim();
                String courier = parts[1].trim();
                Resident recipient = manager.findResidentById(parts[2].trim());
                LocalDateTime arrivalTime = parseDateTime(parts[3].trim());
                LocalDateTime collectionTime = parseDateTime(parts[4].trim());
                ParcelStatus status = ParcelStatus.valueOf(parts[5].trim().toUpperCase());
                ShelfSlot slot = manager.findSlotById(parts[6].trim());
                Staff handledBy = manager.findStaffById(parts[7].trim());
                String collectorName = (parts.length > 8) ? parts[8].trim() : "";
                String collectorContact = (parts.length > 9) ? parts[9].trim() : "";

                manager.addLoadedParcel(new Parcel(
                    tracking, courier, recipient, arrivalTime, collectionTime,
                    status, slot, handledBy, collectorName, collectorContact
                ));
            }
        } catch (Exception e) {
            System.err.println("Error loading parcels.csv: " + e.getMessage());
        }
    }

    private void saveStaff(File file, ParcelManager manager) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            pw.println("staffId,name,phoneNumber,password");
            for (Staff s : manager.getStaffList()) {
                pw.println(String.join(",",
                    safe(s.getId()), safe(s.getName()), safe(s.getPhoneNumber()), safe(s.getPassword())
                ));
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to save staff.csv: " + e.getMessage(), e);
        }
    }

    private void saveResidents(File file, ParcelManager manager) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            pw.println("userId,name,phoneNumber,block,unitNumber");
            for (Resident r : manager.getResidents()) {
                pw.println(String.join(",",
                    safe(r.getId()), safe(r.getName()), safe(r.getPhoneNumber()),
                    safe(r.getBlock()), safe(r.getUnitNumber())
                ));
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to save residents.csv: " + e.getMessage(), e);
        }
    }

    private void saveShelves(File file, ParcelManager manager) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            pw.println("slotId,location,occupied");
            for (ShelfSlot slot : manager.getSlots()) {
                pw.println(String.join(",",
                    safe(slot.getSlotId()), safe(slot.getLocation()), String.valueOf(slot.isOccupied())
                ));
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to save shelves.csv: " + e.getMessage(), e);
        }
    }

    private void saveParcels(File file, ParcelManager manager) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            pw.println("trackingNumber,courierName,recipientId,arrivalTime,collectionTime,status,slotId,staffId,collectorName,collectorContact");
            for (Parcel p : manager.getParcels()) {
                String recipientId = (p.getRecipient() != null) ? p.getRecipient().getId() : "";
                String arrivalStr = (p.getArrivalTime() != null) ? p.getArrivalTime().format(ISO_FORMAT) : "";
                String collectStr = (p.getCollectionTime() != null) ? p.getCollectionTime().format(ISO_FORMAT) : "";
                String statusStr = (p.getStatus() != null) ? p.getStatus().name() : ParcelStatus.STORED.name();
                String slotId = (p.getSlot() != null) ? p.getSlot().getSlotId() : "";
                String staffId = (p.getHandledBy() != null) ? p.getHandledBy().getId() : "";

                pw.println(String.join(",",
                    safe(p.getTrackingNumber()),
                    safe(p.getCourierName()),
                    safe(recipientId),
                    arrivalStr,
                    collectStr,
                    statusStr,
                    safe(slotId),
                    safe(staffId),
                    safe(p.getCollectorName()),
                    safe(p.getCollectorContact())
                ));
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to save parcels.csv: " + e.getMessage(), e);
        }
    }

    private LocalDateTime parseDateTime(String text) {
        if (text == null || text.isEmpty()) {
            return null;
        }
        try {
            return LocalDateTime.parse(text, ISO_FORMAT);
        } catch (Exception ignored) {
            try {
                return LocalDateTime.parse(text, SPACE_FORMAT);
            } catch (Exception e) {
                return LocalDateTime.parse(text);
            }
        }
    }

    private String safe(String value) {
        if (value == null) {
            return "";
        }
        return value.replace(",", " ").replace("\r", "").replace("\n", "").trim();
    }
}
