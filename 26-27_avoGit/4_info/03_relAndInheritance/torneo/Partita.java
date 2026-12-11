package torneo;

// La crea solo il Torneo (composizione)
public class Partita {
    private int numero;
    private int durata;          // in minuti
    private Squadra squadraA;
    private Squadra squadraB;

    public Partita(int numero, int durata, Squadra a, Squadra b) {
        this.numero = numero;
        this.durata = durata;
        this.squadraA = a;
        this.squadraB = b;
    }

    public Squadra getSquadraA() {
        return squadraA;
    }

    public Squadra getSquadraB() {
        return squadraB;
    }
}
