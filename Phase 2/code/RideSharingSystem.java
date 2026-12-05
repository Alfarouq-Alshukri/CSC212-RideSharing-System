import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class RideSharingSystem implements IRideSharingSystem {

    // Rider indexes
    private IBST<Integer, IRider> ridersById;
    private IBST<String, IBST<Integer, IRider>> ridersByName;
    private IBST<String, IBST<Integer, IRider>> ridersByHomeCity;

    // Driver indexes
    private IBST<Integer, IDriver> driversById;
    private IBST<String, IDriver> driversByPlate;
    private IBST<VehicleType, IBST<Integer, IDriver>> driversByVehicleType;

    // Ride indexes
    private IBST<Integer, IRide> ridesById;
    private IBST<String, IBST<Integer, IRide>> ridesByPickupLocation;
    private IBST<IDateTime, IBST<Integer, IRide>> ridesByPickupTime;

    private int nextRideId = 1;

    public RideSharingSystem() {
        ridersById = new BST<Integer, IRider>();
        ridersByName = new BST<String, IBST<Integer, IRider>>();
        ridersByHomeCity = new BST<String, IBST<Integer, IRider>>();

        driversById = new BST<Integer, IDriver>();
        driversByPlate = new BST<String, IDriver>();
        driversByVehicleType = new BST<VehicleType, IBST<Integer, IDriver>>();

        ridesById = new BST<Integer, IRide>();
        ridesByPickupLocation = new BST<String, IBST<Integer, IRide>>();
        ridesByPickupTime = new BST<IDateTime, IBST<Integer, IRide>>();
    }

    // ------------------------------------------------------- CSV loading

    
    public int loadRidersFromCSV(String ridersFilePath) {
        if (ridersFilePath == null)
            return -1;

        IRider[] riders = new IRider[100];
        int count = 0;

        try {
            BufferedReader reader = new BufferedReader(new FileReader(ridersFilePath));

            try {
                String line;
                while ((line = reader.readLine()) != null) {
                    try {
                        String[] info = columns(line, 5);

                        IRider rider = new Rider(
                                Integer.parseInt(info[0]),
                                info[1],
                                info[2],
                                info[3],
                                info[4]);

                        if (count == riders.length) {
                            IRider[] larger = new IRider[riders.length * 2];

                            for (int i = 0; i < count; i++)
                                larger[i] = riders[i];

                            riders = larger;
                        }

                        riders[count++] = rider;

                    } catch (IllegalArgumentException e) {
                        // Skip invalid rows.
                    }
                }
            } finally {
                try {
                    reader.close();
                } catch (IOException e) {
                    // Ignore closing errors.
                }
            }

        } catch (IOException e) {
            return -1;
        }

        return addRidersBalanced(riders, 0, count - 1);
    }
    
    private int addRidersBalanced(IRider[] riders, int left, int right) {
        if (left > right)
            return 0;

        int mid = left + (right - left) / 2;
        int loaded;
        if(addRider(riders[mid]))
            loaded = 1;
        else
            loaded =  0;

        loaded += addRidersBalanced(riders, left, mid - 1);
        loaded += addRidersBalanced(riders, mid + 1, right);

        return loaded;
    }

    
    public int loadDriversFromCSV(String driversFilePath) {
        if (driversFilePath == null)
            return -1;

        IDriver[] drivers = new IDriver[30];
        int count = 0;

        try {
            BufferedReader reader = new BufferedReader(new FileReader(driversFilePath));

            try {
                String line;
                while ((line = reader.readLine()) != null) {
                    try {
                        String[] info = columns(line, 5);

                        IDriver driver = new Driver(
                                Integer.parseInt(info[0]),
                                info[1],
                                info[2],
                                info[3],
                                VehicleType.valueOf(info[4]));

                        if (count == drivers.length) {
                            IDriver[] larger = new IDriver[drivers.length * 2];

                            for (int i = 0; i < count; i++)
                                larger[i] = drivers[i];

                            drivers = larger;
                        }

                        drivers[count++] = driver;

                    } catch (IllegalArgumentException e) {
                        // Skip invalid rows.
                    }
                }
            } finally {
                try {
                    reader.close();
                } catch (IOException e) {
                    // Ignore closing errors.
                }
            }

        } catch (IOException e) {
            return -1;
        }

        return addDriversBalanced(drivers, 0, count - 1);
    }

    private int addDriversBalanced(IDriver[] drivers, int left, int right) {
        if (left > right)
            return 0;

        int mid = left + (right - left) / 2;
        int loaded;
        
        if(addDriver(drivers[mid]))
            loaded = 1;
        else
            loaded = 0;

        loaded += addDriversBalanced(drivers, left, mid - 1);
        loaded += addDriversBalanced(drivers, mid + 1, right);

        return loaded;
    }


    public int loadRidesFromCSV(String ridesFilePath) {
        if (ridesFilePath == null)
            return -1;

        BufferedReader reader = null;
        int loaded = 0;

        try {
            reader = new BufferedReader(new FileReader(ridesFilePath));
            String line;

            while ((line = reader.readLine()) != null) {
                try {
                    String[] info = columns(line, 7);

                    IDateTime pickup = parseDateTime(info[2]);
                    IDateTime dropoff = parseDateTime(info[3]);
                    ITimeSlot slot = new TimeSlot(pickup, dropoff);

                    int driverId = Integer.parseInt(info[5]);

                    String[] ids = info[6].split(";", -1);
                    int[] riderIds = new int[ids.length];

                    for (int i = 0; i < ids.length; i++)
                        riderIds[i] = Integer.parseInt(ids[i].trim());

                    int rideId = -1;

                    if (info[0].equals("PRIVATE") && riderIds.length == 1)
                        rideId = schedulePrivateRide(
                                info[1], info[4], slot,
                                riderIds[0], driverId);

                    else if (info[0].equals("SHARED"))
                        rideId = scheduleSharedRide(
                                info[1], info[4], slot,
                                riderIds, driverId);

                    if (rideId != -1)
                        loaded++;

                } catch (IllegalArgumentException e) {
                    // Skip invalid rows.
                }
            }

        } catch (IOException e) {
            return -1;
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e) {
                    // Ignore closing errors.
                }
            }
        }

        return loaded;
    }

    private static String[] columns(String line, int expected) {
        String[] values = line.split(",", -1);

        if (values.length != expected)
            throw new IllegalArgumentException("Incorrect CSV column count");

        for (int i = 0; i < values.length; i++) {
            values[i] = values[i].trim();

            if (values[i].length() == 0)
                throw new IllegalArgumentException("CSV fields cannot be empty");
        }

        return values;
    }

    private static IDateTime parseDateTime(String text) {
        if (!text.matches("\\d{2}/\\d{2}/\\d{4} \\d{2}:\\d{2}"))
            throw new IllegalArgumentException("Invalid date/time format");

        String[] parts = text.split("[/ :]");

        return new DateTime(
                Integer.parseInt(parts[2]),
                Integer.parseInt(parts[0]),
                Integer.parseInt(parts[1]),
                Integer.parseInt(parts[3]),
                Integer.parseInt(parts[4]));
    }

    // ------------------------------------------------------- riders

    public boolean addRider(IRider rider) {
        if (rider == null || rider.getName() == null
                || rider.getHomeCity() == null
                || ridersById.findKey(rider.getId()))
            return false;

        if (!ridersById.insert(rider.getId(), rider))
            return false;

        if (!addToIndex(ridersByName, rider.getName(),
                rider.getId(), rider)) {
            ridersById.removeKey(rider.getId());
            return false;
        }

        if (!addToIndex(ridersByHomeCity, rider.getHomeCity(),
                rider.getId(), rider)) {
            removeFromIndex(ridersByName, rider.getName(), rider.getId());
            ridersById.removeKey(rider.getId());
            return false;
        }

        return true;
    }

    public IRider searchRiderById(int riderId) {
        if (ridersById.findKey(riderId))
            return ridersById.retrieve();

        return null;
    }

    public LinkedList<IRider> searchRidersByName(String fullName) {
        if (fullName != null && ridersByName.findKey(fullName))
            return ridersByName.retrieve().inOrder();

        return new LinkedList<IRider>();
    }

    public LinkedList<IRider> searchRidersByHomeCity(String homeCity) {
        if (homeCity != null && ridersByHomeCity.findKey(homeCity))
            return ridersByHomeCity.retrieve().inOrder();

        return new LinkedList<IRider>();
    }

    public LinkedList<IRider> getAllRiders() {
        return ridersById.inOrder();
    }

    public boolean removeRider(int riderId) {
        IRider rider = searchRiderById(riderId);

        if (rider == null)
            return false;

        LinkedList<IRide> rides = rider.getSchedule().inOrder();

        if (!rides.empty()) {
            rides.findFirst();

            while (true) {
                IRide ride = rides.retrieve();

                if (ride instanceof IPrivateRide) {
                    cancelRide(ride.getRideId());
                } else {
                    ISharedRide shared = (ISharedRide) ride;

                    shared.removeParticipantById(riderId);
                    rider.getSchedule().removeKey(ride.getTimeSlot());

                    if (shared.isEmpty())
                        cancelRide(ride.getRideId());
                }

                if (rides.last())
                    break;

                rides.findNext();
            }
        }

        removeFromIndex(ridersByName, rider.getName(), riderId);
        removeFromIndex(ridersByHomeCity, rider.getHomeCity(), riderId);

        return ridersById.removeKey(riderId);
    }

    // ------------------------------------------------------- drivers

    public boolean addDriver(IDriver driver) {
        if (driver == null || driver.getVehiclePlate() == null
                || driver.getVehicleType() == null
                || driversById.findKey(driver.getId())
                || driversByPlate.findKey(driver.getVehiclePlate()))
            return false;

        if (!driversById.insert(driver.getId(), driver))
            return false;

        if (!driversByPlate.insert(driver.getVehiclePlate(), driver)) {
            driversById.removeKey(driver.getId());
            return false;
        }

        if (!addToIndex(driversByVehicleType, driver.getVehicleType(),
                driver.getId(), driver)) {
            driversByPlate.removeKey(driver.getVehiclePlate());
            driversById.removeKey(driver.getId());
            return false;
        }

        return true;
    }

    public IDriver searchDriverById(int driverId) {
        if (driversById.findKey(driverId))
            return driversById.retrieve();

        return null;
    }

    public LinkedList<IDriver> searchDriversByVehicleType(VehicleType vehicleType) {

        if (vehicleType != null && driversByVehicleType.findKey(vehicleType))
            return driversByVehicleType.retrieve().inOrder();

        return new LinkedList<IDriver>();
    }

    public LinkedList<IDriver> getAllDrivers() {
        return driversById.inOrder();
    }

    public boolean removeDriver(int driverId) {
        IDriver driver = searchDriverById(driverId);

        if (driver == null)
            return false;

        LinkedList<IRide> rides = driver.getSchedule().inOrder();

        if (!rides.empty()) {
            rides.findFirst();

            while (true) {
                cancelRide(rides.retrieve().getRideId());

                if (rides.last())
                    break;

                rides.findNext();
            }
        }

        driversByPlate.removeKey(driver.getVehiclePlate());
        removeFromIndex(driversByVehicleType, driver.getVehicleType(), driverId);

        return driversById.removeKey(driverId);
    }

    // ------------------------------------------------------- rides

    public int schedulePrivateRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, int riderId, int driverId) {

        IRider rider = searchRiderById(riderId);
        IDriver driver = searchDriverById(driverId);

        if (rider == null || driver == null
                || !validRideDetails(pickupLocation, dropoffLocation, timeSlot)
                || rider.getSchedule().findKey(timeSlot)
                || driver.getSchedule().findKey(timeSlot))
            return -1;

        try {
            int rideId = nextRideId;

            PrivateRide ride = new PrivateRide(
                    rideId, pickupLocation, dropoffLocation,
                    timeSlot, rider, driver);

            if (!addRide(ride))
                return -1;

            nextRideId++;
            return rideId;

        } catch (IllegalArgumentException e) {
            return -1;
        }
    }

    public int scheduleSharedRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, int[] riderIds, int driverId) {

        IDriver driver = searchDriverById(driverId);

        if (driver == null || riderIds == null || riderIds.length < 2
                || !validRideDetails(pickupLocation, dropoffLocation, timeSlot)
                || driver.getSchedule().findKey(timeSlot))
            return -1;

        // Check all riders before changing the system.
        IBST<Integer, IRider> participants = new BST<>();

        for (int i = 0; i < riderIds.length; i++) {
            IRider rider = searchRiderById(riderIds[i]);

            if (rider == null || rider.getSchedule().findKey(timeSlot)
                    || !participants.insert(riderIds[i], rider))
                return -1;
        }

        try {
            int rideId = nextRideId;

            SharedRide ride = new SharedRide(
                    rideId, pickupLocation, dropoffLocation,
                    timeSlot, driver);

            for (int i = 0; i < riderIds.length; i++) {
                participants.findKey(riderIds[i]);

                if (!ride.addParticipant(participants.retrieve()))
                    return -1;
            }

            if (!addRide(ride))
                return -1;

            nextRideId++;
            return rideId;

        } catch (IllegalArgumentException e) {
            return -1;
        }
    }

    public boolean cancelRide(int rideId) {
        if (!ridesById.findKey(rideId))
            return false;

        IRide ride = ridesById.retrieve();
        ITimeSlot slot = ride.getTimeSlot();

        ride.getDriver().getSchedule().removeKey(slot);

        if (ride instanceof IPrivateRide) {
            IRider rider = ((IPrivateRide) ride).getRider();
            rider.getSchedule().removeKey(slot);
        } else {
            LinkedList<IRider> participants =
                    ((ISharedRide) ride).getParticipants();

            if (!participants.empty()) {
                participants.findFirst();

                while (true) {
                    participants.retrieve().getSchedule().removeKey(slot);

                    if (participants.last())
                        break;

                    participants.findNext();
                }
            }
        }

        removeRideIndexes(ride);
        return true;
    }

    public LinkedList<IRide> searchRidesByPickupLocation(
            String pickupLocation) {

        if (pickupLocation != null
                && ridesByPickupLocation.findKey(pickupLocation))
            return ridesByPickupLocation.retrieve().inOrder();

        return new LinkedList<IRide>();
    }

    public LinkedList<IRide> searchRidesByRiderName(String riderName) {
        IBST<Integer, IRide> matchingRides = new BST<>();

        if (riderName == null || !ridersByName.findKey(riderName))
            return matchingRides.inOrder();

        LinkedList<IRider> riders = ridersByName.retrieve().inOrder();

        if (!riders.empty()) {
            riders.findFirst();

            while (true) {
                LinkedList<IRide> rides =
                        riders.retrieve().getSchedule().inOrder();

                if (!rides.empty()) {
                    rides.findFirst();

                    while (true) {
                        IRide ride = rides.retrieve();

                        // The ID prevents adding the same ride twice.
                        matchingRides.insert(ride.getRideId(), ride);

                        if (rides.last())
                            break;

                        rides.findNext();
                    }
                }

                if (riders.last())
                    break;

                riders.findNext();
            }
        }

        return matchingRides.inOrder();
    }

    public LinkedList<IRider> getSharedRideParticipants(int rideId) {
        if (ridesById.findKey(rideId)) {
            IRide ride = ridesById.retrieve();

            if (ride instanceof ISharedRide)
                return ((ISharedRide) ride).getParticipants();
        }

        return new LinkedList<IRider>();
    }

    public LinkedList<IRide> getAllRidesAlphabetically() {
        LinkedList<IRide> result = new LinkedList<IRide>();

        LinkedList<IBST<Integer, IRide>> groups =
                ridesByPickupLocation.inOrder();

        if (!groups.empty()) {
            groups.findFirst();

            while (true) {
                addAll(result, groups.retrieve().inOrder());

                if (groups.last())
                    break;

                groups.findNext();
            }
        }

        return result;
    }

    public LinkedList<IRide> searchRidesByPickupTimeRange(
            IDateTime from, IDateTime to) {

        LinkedList<IRide> result = new LinkedList<IRide>();

        if (from == null || to == null || from.compareTo(to) > 0)
            return result;

        LinkedList<IBST<Integer, IRide>> groups =
                ridesByPickupTime.rangeSearch(from, to);

        if (!groups.empty()) {
            groups.findFirst();

            while (true) {
                addAll(result, groups.retrieve().inOrder());

                if (groups.last())
                    break;

                groups.findNext();
            }
        }

        return result;
    }

    public LinkedList<IDriver> findAvailableDrivers(ITimeSlot timeSlot, VehicleType vehicleType) {

        LinkedList<IDriver> result = new LinkedList<IDriver>();

        if (timeSlot == null || vehicleType == null
                || !driversByVehicleType.findKey(vehicleType))
            return result;

        LinkedList<IDriver> drivers =
                driversByVehicleType.retrieve().inOrder();

        if (!drivers.empty()) {
            drivers.findFirst();

            while (true) {
                IDriver driver = drivers.retrieve();

                if (!driver.getSchedule().findKey(timeSlot))
                    result.insert(driver);

                if (drivers.last())
                    break;

                drivers.findNext();
            }
        }

        return result;
    }

    // ------------------------------------------------------- tree statistics

    public int nbKeyCompRiderById(int riderId) {
        return ridersById.nbKeyComp(riderId);
    }

    public int indexSize(IndexName index) {
        if (index == null)
            return -1;

        switch (index) {
            case RIDERS_BY_ID:
                return ridersById.size();
            case RIDERS_BY_NAME:
                return ridersByName.size();
            case RIDERS_BY_HOME_CITY:
                return ridersByHomeCity.size();
            case DRIVERS_BY_ID:
                return driversById.size();
            case DRIVERS_BY_PLATE:
                return driversByPlate.size();
            case DRIVERS_BY_VEHICLE_TYPE:
                return driversByVehicleType.size();
            case RIDES_BY_ID:
                return ridesById.size();
            case RIDES_BY_PICKUP_LOCATION:
                return ridesByPickupLocation.size();
            case RIDES_BY_PICKUP_TIME:
                return ridesByPickupTime.size();
            default:
                return -1;
        }
    }

    public int indexHeight(IndexName index) {
        if (index == null)
            return -1;

        switch (index) {
            case RIDERS_BY_ID:
                return ridersById.height();
            case RIDERS_BY_NAME:
                return ridersByName.height();
            case RIDERS_BY_HOME_CITY:
                return ridersByHomeCity.height();
            case DRIVERS_BY_ID:
                return driversById.height();
            case DRIVERS_BY_PLATE:
                return driversByPlate.height();
            case DRIVERS_BY_VEHICLE_TYPE:
                return driversByVehicleType.height();
            case RIDES_BY_ID:
                return ridesById.height();
            case RIDES_BY_PICKUP_LOCATION:
                return ridesByPickupLocation.height();
            case RIDES_BY_PICKUP_TIME:
                return ridesByPickupTime.height();
            default:
                return -1;
        }
    }

    // ------------------------------------------------------- index helpers

    private <K extends Comparable<K>, T> boolean addToIndex(
            IBST<K, IBST<Integer, T>> index,
            K key, int id, T data) {

        if (index.findKey(key))
            return index.retrieve().insert(id, data);

        IBST<Integer, T> group = new BST<Integer, T>();
        group.insert(id, data);

        return index.insert(key, group);
    }

    private <K extends Comparable<K>, T> void removeFromIndex(
            IBST<K, IBST<Integer, T>> index, K key, int id) {

        if (!index.findKey(key))
            return;

        IBST<Integer, T> group = index.retrieve();
        group.removeKey(id);

        if (group.empty())
            index.removeKey(key);
    }

    private static <T> void addAll(LinkedList<T> result, LinkedList<T> values) {

        if (values.empty())
            return;

        values.findFirst();

        while (true) {
            result.insert(values.retrieve());

            if (values.last())
                break;

            values.findNext();
        }
    }

    // ------------------------------------------------------- ride helpers

    private boolean validRideDetails(String pickup, String dropoff, ITimeSlot slot) {

        return pickup != null && !(pickup.trim().length() == 0)
                && dropoff != null && !(dropoff.trim().length() == 0)
                && slot != null
                && slot.getStart() != null
                && slot.getEnd() != null
                && slot.getStart().compareTo(slot.getEnd()) < 0;
    }

    private boolean addRide(IRide ride) {
        int rideId = ride.getRideId();
        ITimeSlot slot = ride.getTimeSlot();

        if (!ridesById.insert(rideId, ride))
            return false;

        if (!addToIndex(ridesByPickupLocation,
                ride.getPickupLocation(), rideId, ride)) {
            ridesById.removeKey(rideId);
            return false;
        }

        if (!addToIndex(ridesByPickupTime,
                slot.getStart(), rideId, ride)) {
            removeFromIndex(ridesByPickupLocation,
                    ride.getPickupLocation(), rideId);
            ridesById.removeKey(rideId);
            return false;
        }

        if (!ride.getDriver().getSchedule().insert(slot, ride)) {
            removeRideIndexes(ride);
            return false;
        }

        if (ride instanceof IPrivateRide) {
            IRider rider = ((IPrivateRide) ride).getRider();

            if (!rider.getSchedule().insert(slot, ride)) {
                ride.getDriver().getSchedule().removeKey(slot);
                removeRideIndexes(ride);
                return false;
            }

        } else {
            LinkedList<IRider> participants =
                    ((ISharedRide) ride).getParticipants();

            if (!participants.empty()) {
                participants.findFirst();

                while (true) {
                    IRider rider = participants.retrieve();

                    if (!rider.getSchedule().insert(slot, ride)) {
                        // Undo only the schedules inserted so far.
                        participants.findFirst();

                        while (participants.retrieve().getId()
                                != rider.getId()) {
                            participants.retrieve().getSchedule()
                                    .removeKey(slot);
                            participants.findNext();
                        }

                        ride.getDriver().getSchedule().removeKey(slot);
                        removeRideIndexes(ride);
                        return false;
                    }

                    if (participants.last())
                        break;

                    participants.findNext();
                }
            }
        }

        return true;
    }

    private void removeRideIndexes(IRide ride) {
        ridesById.removeKey(ride.getRideId());

        removeFromIndex(ridesByPickupLocation,
                ride.getPickupLocation(), ride.getRideId());

        removeFromIndex(ridesByPickupTime,
                ride.getTimeSlot().getStart(), ride.getRideId());
    }
}
