package torneo;

// Esiste anche senza squadra
public class Giocatore {
    private String nickname;
    private int eta;
    private int livello;         // da 1 a 10

    public Giocatore(String nickname, int eta, int livello) {
        this.nickname = nickname;
        this.eta = eta;
        this.livello = livello;
    }
}
