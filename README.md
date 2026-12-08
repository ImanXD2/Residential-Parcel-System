# Residential Parcel Tracking System

Java (Swing) desktop application for **DITP3113 / DFDS 2553 Object Oriented Programming**.

## Folder Structure

- `src/model/` — Domain classes (`Person`, `Staff`, `Resident`, `ShelfSlot`, `Parcel`, `ParcelStatus`)
- `src/exception/` — Custom exceptions (`DuplicateTrackingException`, `InvalidInputException`, `ParcelNotFoundException`)
- `src/service/` — Business logic (`ParcelManager`)
- `src/util/` — CSV file persistence (`FileHandler`)
- `src/gui/` — Java Swing frames, panels, and dialogs
- `data/` — Local `.csv` storage files (`staff.csv`, `residents.csv`, `shelves.csv`, `parcels.csv`)
- `assets/icons/` — Icons and images used in the Swing UI

## CSV Schema Contract

- `staff.csv`: `staffId,name,phoneNumber,password`
- `residents.csv`: `userId,name,phoneNumber,block,unitNumber`
- `shelves.csv`: `slotId,location,occupied`
- `parcels.csv`: `trackingNumber,courierName,recipientId,arrivalTime,collectionTime,status,slotId,staffId,collectorName,collectorContact`

## DateTime Format

Use ISO-8601 `LocalDateTime` string format: `yyyy-MM-ddTHH:mm:ss` (e.g., `2026-12-06T14:30:00`), or empty if not yet collected.

scientist reveals the hi
