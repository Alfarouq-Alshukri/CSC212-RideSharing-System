package info;

public class PrivateRide extends Ride implements IPrivateRide {
	 private IRider rider;

	    public PrivateRide(int rideId, String pickupLocation, String dropoffLocation,
	                       ITimeSlot timeSlot, IRider rider, IDriver driver) {
	        super(rideId, pickupLocation, dropoffLocation, timeSlot, driver);
	        if (rider == null)
	            throw new IllegalArgumentException("Rider is required");
	        this.rider = rider;
	    }

	    public IRider getRider() {
	        return rider;
	    }

	    public boolean hasRider(int riderId) {
	        return rider.getId() == riderId;
	    }

	    @Override
	    public String toString() {
	        return "[Private] " + super.toString()
	                + "\nRider: " + rider.getName() + " (ID " + rider.getId() + ")";
	    }
}
