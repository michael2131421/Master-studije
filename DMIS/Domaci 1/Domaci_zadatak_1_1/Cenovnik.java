public class Cenovnik {

    private final int[] putarine;

    public Cenovnik(int[] putarine) {
        if (putarine == null) {
            throw new IllegalArgumentException("Niz putarina ne sme biti null.");
        }

        this.putarine = putarine.clone();
    }

    public int dohvatiBrojKategorija() {
        return putarine.length;
    }

    public int dohvatiPutarinu(int kategorija) {
        if (kategorija < 0 || kategorija >= putarine.length) {
            throw new IllegalArgumentException(
                "Neispravna kategorija: " + kategorija
            );
        }

        return putarine[kategorija];
    }
}
