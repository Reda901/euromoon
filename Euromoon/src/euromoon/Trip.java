package euromoon;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


public class Trip {

    private String from;
    private String to;
    private LocalDateTime departure;

    private Train train; // later gekoppeld
    private List<Ticket> tickets = new ArrayList<>();


    private List<Personnel> personnel = new ArrayList<>();

    public Trip(String from, String to, LocalDateTime departure) {
        this.from = from;
        this.to = to;
        this.departure = departure;
    }

    public String getFrom() { return from; }
    public String getTo() { return to; }
    public LocalDateTime getDeparture() { return departure; }

    public Train getTrain() { return train; }
    public void setTrain(Train train) { this.train = train; }

    public List<Ticket> getTickets() { return tickets; }
    public void addTicket(Ticket ticket) { tickets.add(ticket); }

    public List<Personnel> getPersonnel() { return personnel; }
    public void addPersonnel(Personnel p) { personnel.add(p); }

    @Override
    public String toString() {
        return from + " -> " + to + " (" + departure + ")";
    }
}
