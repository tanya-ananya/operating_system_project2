public class Jobs {
    public int id;
    public int payload;
    public int units;
    public int stopNum;

    public Jobs(int id, int seed) {
        this.id = id;
        this.payload = (37 * id + 11 * seed) % 1000;
        this.units = 1 + ((id + seed) % 5);
        this.stopNum = 0;
    }

    public Jobs(int stopNum) {
        this.id = 0;
        this.payload = 0;
        this.units = 0;
        this.stopNum = stopNum;
    }

    public static Jobs stop(int num) {
        return new Jobs(num);
    }

    public boolean stopOrNot() {
        return stopNum > 0;
    }

    public String label() {
        return stopOrNot() ? "STOP" + stopNum : Integer.toString(id);
    }

    public int result() {
        return payload * units + id;
    }
}
