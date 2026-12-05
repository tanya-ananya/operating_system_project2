public class Jobs {
    public int id;
    public int payload;
    public int units;

    public Jobs(int id, int seed) {
        this.id = id;
        this.payload = (37 * id + 11 * seed) % 1000;
        this.units = 1 + ((id + seed) % 5);
    }

    public int result() {
        return payload * units + id;
    }
}
