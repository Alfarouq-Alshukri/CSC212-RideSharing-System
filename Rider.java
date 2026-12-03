package info;

public class Rider extends Person implements IRider {
	private  String email;
    private String homeCity;

    public Rider(int id, String name, String email, String phoneNumber, String homeCity) {
        super(id, name, phoneNumber);
        if (email == null || email.trim().isEmpty())
            throw new IllegalArgumentException("Email is required");
        if (homeCity == null || homeCity.trim().isEmpty())
            throw new IllegalArgumentException("Home city is required");
        this.email = email;
        this.homeCity = homeCity;
    }

    public String getEmail() {
        return email;
    }

    public String getHomeCity() {
        return homeCity;
    }

    @Override
    public int compareTo(IRider other) {
        return Integer.compare(getId(), other.getId());
    }

    @Override
    public String toString() {
        return super.toString() + "\nEmail: " + email + "\nHome City: " + homeCity;
    }
}
