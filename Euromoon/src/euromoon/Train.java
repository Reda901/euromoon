package euromoon;


public class Train {

    private String locomotiveType; // "Class 373" or "Class 374"
    private int maxWagons;
    private int wagonCount;

    public Train(String locomotiveType) {
        this.locomotiveType = locomotiveType;

        if (locomotiveType.equalsIgnoreCase("Class 374")) {
            this.maxWagons = 14;
        } else {
            this.maxWagons = 12; // default = Class 373
        }
        this.wagonCount = 0;
    }

    public boolean addWagon() {
        if (wagonCount >= maxWagons) return false;
        wagonCount++;
        return true;
    }

    public String getLocomotiveType() { return locomotiveType; }
    public int getMaxWagons() { return maxWagons; }
    public int getWagonCount() { return wagonCount; }


    public int getCapacity() { return 80; }

    @Override
    public String toString() {
        return locomotiveType + " (wagons: " + wagonCount + "/" + maxWagons + ")";
    }
}
