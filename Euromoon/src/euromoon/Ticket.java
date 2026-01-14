package euromoon;


public class Ticket {

    private Passenger passenger;
    private String travelClass; // "FIRST" or "SECOND"

    public Ticket(Passenger passenger, String travelClass) {
        this.passenger = passenger;
        this.travelClass = travelClass;
    }

    public Passenger getPassenger() { return passenger; }
    public String getTravelClass() { return travelClass; }
}
