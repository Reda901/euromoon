package euromoon;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner sc = new Scanner(System.in);

    private static final List<Passenger> passengers = new ArrayList<>();
    private static final List<Trip> trips = new ArrayList<>();
    private static final List<Personnel> personeelPool = new ArrayList<>();

    public static void main(String[] args) {
        vulPersoneelPool();

        while (true) {
            System.out.println("1) Registreer passagier");
            System.out.println("2) Maak reis aan");
            System.out.println("3) Koppel trein aan reis");
            System.out.println("4) Verkoop ticket");
            System.out.println("5) Print boardinglijst");
            System.out.println("0) Afsluiten");
            System.out.print("Keuze: ");

            String keuze = sc.nextLine().trim();

            switch (keuze) {
                case "1" -> optie1();
                case "2" -> optie2();
                case "3" -> optie3();
                case "4" -> optie4();
                case "5" -> optie5();
                case "0" -> { System.out.println("Tot ziens!"); return; }
                default -> System.out.println("Ongeldig. Probeer opnieuw.");
            }
            System.out.println();
        }
    }


    private static void optie1() {
        System.out.println("== Passagier ==");
        String fn = lees("Voornaam: ");
        String ln = lees("Achternaam: ");
        String rrn = leesRrn("Rijksregisternummer (mag met . en -): ");
        LocalDate bd = leesDatum("Geboortedatum (YYYY-MM-DD): ");

        for (Passenger p : passengers) {
            if (p.getNationalId().equalsIgnoreCase(rrn)) {
                System.out.println("Bestaat al. Probeer opnieuw.");
                return;
            }
        }

        Passenger p = new Passenger(fn, ln, rrn, bd);
        passengers.add(p);
        System.out.println("OK: " + p);
    }


    private static void optie2() {
        System.out.println("== Reis ==");
        String from = lees("Vertrekstation: ");
        String to = lees("Aankomststation: ");
        if (from.equalsIgnoreCase(to)) {
            System.out.println("Zelfde station. Probeer opnieuw.");
            return;
        }

        LocalDateTime dt = leesDatumTijd("Vertrektijd (bv 2026-03-05T12:30): ");
        Trip t = new Trip(from, to, dt);


        voegMinimumPersoneelToe(t);

        trips.add(t);
        System.out.println("OK: " + t);
        System.out.println("Personeel toegevoegd: 1 bestuurder + 3 stewards");
    }


    private static void optie3() {
        System.out.println("== Trein koppelen ==");
        Trip trip = kiesTrip();
        if (trip == null) return;

        String type = leesType("Locomotief (373/374): ");
        Train train = new Train(type);

        int max = train.getMaxWagons();
        int wagons = leesInt("Aantal wagons (0-" + max + "): ", 0, max);
        for (int i = 0; i < wagons; i++) train.addWagon();

        trip.setTrain(train);
        System.out.println("OK: " + train);
    }


    private static void optie4() {
        System.out.println("== Ticket ==");
        Passenger p = kiesPassenger();
        if (p == null) return;

        Trip trip = kiesTrip();
        if (trip == null) return;

        if (trip.getTrain() == null) {
            System.out.println("Geen trein gekoppeld. Probeer opnieuw.");
            return;
        }


        if (trip.getTickets().size() >= 80) {
            System.out.println("Trein is vol (80). Probeer opnieuw.");
            return;
        }

        String cls = leesKlasse("Klasse (FIRST/SECOND): ");
        Ticket ticket = new Ticket(p, cls);
        trip.addTicket(ticket);

        System.out.println("OK: ticket verkocht.");
    }


    private static void optie5() {
        System.out.println("== Boardinglijst ==");
        Trip trip = kiesTrip();
        if (trip == null) return;

        if (trip.getTrain() == null) {
            System.out.println("Geen trein gekoppeld. Probeer opnieuw.");
            return;
        }

        if (trip.getTickets().isEmpty()) {
            System.out.println("Geen tickets. Probeer opnieuw.");
            return;
        }

        int drivers = 0, stewards = 0;
        for (Personnel p : trip.getPersonnel()) {
            if (p.getRole().equalsIgnoreCase("BESTUURDER")) drivers++;
            if (p.getRole().equalsIgnoreCase("STEWARD")) stewards++;
        }
        if (drivers < 1 || stewards < 3) {
            System.out.println("Te weinig personeel (min 1 bestuurder + 3 stewards). Probeer opnieuw.");
            return;
        }

        String tijd = trip.getDeparture().toString().replace(":", "-");
        String file = trip.getFrom().replace(" ", "_") + "_"
                + trip.getTo().replace(" ", "_") + "_"
                + tijd + ".txt";

        try (BufferedWriter out = new BufferedWriter(new FileWriter(file))) {

            out.write("EUROMOON - BOARDINGLIJST");
            out.newLine();
            out.write("Reis: " + trip.getFrom() + " -> " + trip.getTo());
            out.newLine();
            out.write("Vertrek: " + trip.getDeparture());
            out.newLine();
            out.write("Trein: " + trip.getTrain());
            out.newLine();
            out.write("----------------------------------");
            out.newLine();

            // ✅ personeel printen
            out.write("Personeel:");
            out.newLine();
            for (Personnel per : trip.getPersonnel()) {
                out.write("- " + per);
                out.newLine();
            }
            out.write("----------------------------------");
            out.newLine();

            // ✅ passagiers printen
            out.write("Passagiers:");
            out.newLine();
            int nr = 1;
            for (Ticket t : trip.getTickets()) {
                Passenger p = t.getPassenger();
                out.write(nr + ") "
                        + p.getFirstName() + " " + p.getLastName()
                        + " | RRN: " + p.getNationalId()
                        + " | Geboorte: " + p.getBirthDate()
                        + " | Klasse: " + t.getTravelClass());
                out.newLine();
                nr++;
            }

            out.write("----------------------------------");
            out.newLine();
            out.write("Totaal tickets: " + trip.getTickets().size());
            out.newLine();

            System.out.println("OK: boardinglijst aangemaakt: " + file);

        } catch (IOException e) {
            System.out.println("Fout bij schrijven. Probeer opnieuw.");
        }
    }



    private static void vulPersoneelPool() {
        if (!personeelPool.isEmpty()) return;

        Personnel bestuurder = new Personnel("BESTUURDER","Jan","Peeters","P-001", LocalDate.of(1980,1,1));
        bestuurder.addCertification("Veiligheid");

        Personnel s1 = new Personnel("STEWARD","Sara","Ali","P-002", LocalDate.of(1995,5,5));
        s1.addCertification("Toerisme");

        Personnel s2 = new Personnel("STEWARD","Tom","Janssens","P-003", LocalDate.of(1996,6,6));
        s2.addCertification("Veiligheid");

        Personnel s3 = new Personnel("STEWARD","Lina","Rossi","P-004", LocalDate.of(1997,7,7));
        s3.addCertification("Toerisme");


        Personnel bagage = new Personnel("BAGAGE","Nico","Vermeulen","P-005", LocalDate.of(1990,3,3));
        bagage.addCertification("Rijbewijs A3 (onderhoudsspoorwagens)");

        personeelPool.add(bestuurder);
        personeelPool.add(s1);
        personeelPool.add(s2);
        personeelPool.add(s3);
        personeelPool.add(bagage);
    }

    private static void voegMinimumPersoneelToe(Trip trip) {

        if (!trip.getPersonnel().isEmpty()) return;

        int drivers = 0, stewards = 0;

        for (Personnel p : personeelPool) {
            if (p.getRole().equalsIgnoreCase("BESTUURDER") && drivers < 1) {
                trip.addPersonnel(p);
                drivers++;
            } else if (p.getRole().equalsIgnoreCase("STEWARD") && stewards < 3) {
                trip.addPersonnel(p);
                stewards++;
            }

            if (drivers == 1 && stewards == 3) break;
        }
    }



    private static String lees(String msg) {
        while (true) {
            System.out.print(msg);
            String s = sc.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.println("Leeg. Probeer opnieuw.");
        }
    }

    private static int leesInt(String msg, int min, int max) {
        while (true) {
            System.out.print(msg);
            try {
                int v = Integer.parseInt(sc.nextLine().trim());
                if (v < min || v > max) {
                    System.out.println("Buiten bereik. Probeer opnieuw.");
                    continue;
                }
                return v;
            } catch (NumberFormatException e) {
                System.out.println("Geen getal. Probeer opnieuw.");
            }
        }
    }

    private static LocalDate leesDatum(String msg) {
        while (true) {
            System.out.print(msg);
            try { return LocalDate.parse(sc.nextLine().trim()); }
            catch (DateTimeParseException e) { System.out.println("Fout invoer . Probeer opnieuw."); }
        }
    }

    private static LocalDateTime leesDatumTijd(String msg) {
        while (true) {
            System.out.print(msg);
            try { return LocalDateTime.parse(sc.nextLine().trim()); }
            catch (DateTimeParseException e) { System.out.println("Fout invoer. Probeer opnieuw."); }
        }
    }


    private static String leesRrn(String msg) {
        while (true) {
            String s = lees(msg);
            String digits = s.replaceAll("\\D", ""); // enkel cijfers
            if (digits.length() == 11) return digits;
            System.out.println("Geef 11 cijfers (punten/streepjes mogen). Probeer opnieuw.");
        }
    }

    private static String leesKlasse(String msg) {
        while (true) {
            String s = lees(msg).toUpperCase();
            if (s.equals("FIRST") || s.equals("SECOND")) return s;
            System.out.println("Kies FIRST of SECOND. Probeer opnieuw.");
        }
    }


    private static String leesType(String msg) {
        while (true) {
            String s = lees(msg).trim();

            if (s.equals("373")) return "Class 373";
            if (s.equals("374")) return "Class 374";

            if (s.equalsIgnoreCase("Class 373")) return "Class 373";
            if (s.equalsIgnoreCase("Class 374")) return "Class 374";

            System.out.println("Kies 373 of 374 (of Class 373 / Class 374). Probeer opnieuw.");
        }
    }

    private static Passenger kiesPassenger() {
        if (passengers.isEmpty()) {
            System.out.println("Geen passagiers. Eerst optie 1.");
            return null;
        }
        for (int i = 0; i < passengers.size(); i++)
            System.out.println((i + 1) + ") " + passengers.get(i));
        int idx = leesInt("Kies nummer: ", 1, passengers.size());
        return passengers.get(idx - 1);
    }

    private static Trip kiesTrip() {
        if (trips.isEmpty()) {
            System.out.println("Geen reizen. Eerst optie 2.");
            return null;
        }
        for (int i = 0; i < trips.size(); i++)
            System.out.println((i + 1) + ") " + trips.get(i));
        int idx = leesInt("Kies nummer: ", 1, trips.size());
        return trips.get(idx - 1);
    }
}
