package Hms.utility;

public class Ward {
	public static final String[] WARD_NAMES = {
            "GENERAL", "ICU", "PRIVATE"
    };

    public static final int[] WARD_CAPACITY = {
            20, 10, 5
    };
    
    private String wardName;
    private int totalBeds;
    private int occupiedBeds;

    public Ward(String wardName, int totalBeds) {
        this.wardName = wardName;
        this.totalBeds = totalBeds;
        this.occupiedBeds = 0;  // initially no beds are taken
    }

    public String getWardName() {
        return wardName;
    }

    public int getTotalBeds() {
        return totalBeds;
    }

    public int getOccupiedBeds() {
        return occupiedBeds;
    }

    // Check if bed is available
    public boolean hasAvailableBeds() {
        return occupiedBeds < totalBeds;
    }

    // Occupy a bed
    public void occupyBed() {
        if (!hasAvailableBeds()) {
            throw new RuntimeException("No beds available in " + wardName);
        }
        occupiedBeds++;
    }

    // Release a bed
    public void releaseBed() {
        if (occupiedBeds > 0) {
            occupiedBeds--;
        }
    }

    @Override
    public String toString() {
        return wardName + " (Occupied: " + occupiedBeds + "/" + totalBeds + ")";
    }
}
