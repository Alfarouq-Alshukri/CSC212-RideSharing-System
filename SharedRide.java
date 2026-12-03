package info;

public class SharedRide extends Ride implements ISharedRide {
	private IBST<Integer, IRider> participants;

    public SharedRide(int rideId, String pickupLocation, String dropoffLocation,
                      ITimeSlot timeSlot, IDriver driver) {
        super(rideId, pickupLocation, dropoffLocation, timeSlot, driver);
        participants = new BST<Integer, IRider>();
    }

    // Participants sorted by rider ID. O(n).
    public LinkedList<IRider> getParticipants() {
        return participants.inOrder();
    }

    // Returns false if the rider is already a participant. O(h).
    public boolean addParticipant(IRider rider) {
        return participants.insert(rider.getId(), rider);
    }

    // Returns false if the rider is not a participant. O(h).
    public boolean removeParticipantById(int riderId) {
        return participants.removeKey(riderId);
    }

    public boolean isEmpty() {
        return participants.empty();
    }

    // O(h): one BST search by rider ID.
    public boolean hasRider(int riderId) {
        return participants.findKey(riderId);
    }

    @Override
    public String toString() {
        return "[Shared] " + super.toString()
                + "\nParticipants: " + participants.size();
    }
}
