public class KategorizovanoVozilo implements Kategorizovano {

    private final int kategorija;

    public KategorizovanoVozilo(int kategorija) {
        this.kategorija = kategorija;
    }

    @Override
    public int dohvatiKategoriju() {
        return kategorija;
    }
}
