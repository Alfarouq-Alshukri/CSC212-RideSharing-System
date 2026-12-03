package info;

public abstract class Ride implements IRide{
	 private  int rideId;
	    private  String pickupLocation;
	    private  String dropoffLocation;
	    private  ITimeSlot timeSlot;
	    private  IDriver driver;

	    public Ride(int rideId, String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, IDriver driver) {
	        if (pickupLocation == null || pickupLocation.trim().isEmpty())
	            throw new IllegalArgumentException("Pickup location is required");
	        if (dropoffLocation == null || dropoffLocation.trim().isEmpty())
	            throw new IllegalArgumentException("Drop-off location is required");
	        if (timeSlot == null)
	            throw new IllegalArgumentException("Time slot is required");
	        if (driver == null)
	            throw new IllegalArgumentException("Driver is required");
	        this.rideId = rideId;
	        this.pickupLocation = pickupLocation;
	        this.dropoffLocation = dropoffLocation;
	        this.timeSlot = timeSlot;
	        this.driver = driver;
	    }

	    public int getRideId() {
	        return rideId;
	    }

	    public String getPickupLocation() {
	        return pickupLocation;
	    }

	    public String getDropoffLocation() {
	        return dropoffLocation;
	    }

	    public ITimeSlot getTimeSlot() {
	        return timeSlot;
	    }

	    public IDriver getDriver() {
	        return driver;
	    }

	    // Implemented by PrivateRide and SharedRide.
	    public abstract boolean hasRider(int riderId);

	    // Compares rides by ride ID (negative, zero, or positive).
	    @Override
	    public int compareTo(IRide other) {
	        return Integer.compare(rideId, other.getRideId());
	    }

	    @Override
	    public String toString() {
	        return "Ride ID: " + rideId
	                + "\nPickup: " + pickupLocation
	                + "\nDrop-off: " + dropoffLocation
	                + "\nTime: " + timeSlot.getStart() + " - " + timeSlot.getEnd()
	                + "\nDriver: " + driver.getName() + " (ID " + driver.getId() + ")";
	    }
}
