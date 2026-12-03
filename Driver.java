package info;

public class Driver  extends Person implements IDriver{
	 private final String vehiclePlate;
	 private final VehicleType vehicleType;

	    // Throws IllegalArgumentException if the phone number is not exactly 10 digits (checked in Person),
	    // if the plate is not 3 uppercase letters followed by 4 digits, or if the vehicle type is null.
	    public Driver(int id, String name, String phoneNumber, String vehiclePlate, VehicleType vehicleType) {
	        super(id, name, phoneNumber);
	        checkPlate(vehiclePlate);
	        if (vehicleType == null)
	            throw new IllegalArgumentException("Vehicle type is required");
	        this.vehiclePlate = vehiclePlate;
	        this.vehicleType = vehicleType;
	    }

	    public String getVehiclePlate() {
	        return vehiclePlate;
	    }

	    public VehicleType getVehicleType() {
	        return vehicleType;
	    }

	    // Throws IllegalArgumentException unless the plate is 3 uppercase letters followed by 4 digits.
	    private static void checkPlate(String vehiclePlate) {
	        if (vehiclePlate == null || vehiclePlate.length() != 7)
	            throw new IllegalArgumentException("Vehicle plate must be 3 uppercase letters followed by 4 digits");
	        for (int i = 0; i < 3; i++) {
	            char c = vehiclePlate.charAt(i);
	            if (c < 'A' || c > 'Z')
	                throw new IllegalArgumentException("First 3 characters must be uppercase letters");
	        }
	        for (int i = 3; i < 7; i++) {
	            char c = vehiclePlate.charAt(i);
	            if (c < '0' || c > '9')
	                throw new IllegalArgumentException("Last 4 characters must be digits");
	        }
	    }

	    // Compares drivers by ID (negative, zero, or positive).
	    @Override
	    public int compareTo(IDriver other) {
	        return Integer.compare(getId(), other.getId());
	    }

	    @Override
	    public String toString() {
	        return super.toString() + "\nVehicle Plate: " + vehiclePlate + "\nVehicle Type: " + vehicleType;
	    }
}
