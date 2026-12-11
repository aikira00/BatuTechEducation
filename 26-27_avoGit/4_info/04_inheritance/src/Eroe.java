
// SOTTOCLASSE
public class Eroe extends Personaggio {
    private String arma;

    public Eroe(String nome, String arma) {
        // super(...) (con parentesi tonde) = chiama il costruttore del padre (solo dentro un costruttore, alla riga 1).
        super(nome);              // -> Chiama il costruttore del padre (OBBLIGATORIO in 1ª riga)
        this.arma = arma;
    }

    @Override
    public void attacca() {
        //super.metodo() (con il punto) = serve solo se hai fatto l'override di quel metodo e vuoi comunque eseguire anche il codice del padre.
        // Se non hai fatto override, basta scrivere metodo().

        saluta();                 // -> Chiama metodo ereditato dal padre (basta il nome)

        super.attacca();          // -> Chiama la versione DEL PADRE di attacca() (serve super.)

        // System.out.println(nome); // ERRORE: nome è private nel padre
        System.out.println(getNome() + " colpisce con " + arma + "!"); // -> Usa il getter
    }

    public void usaPozione() { // Metodo specifico solo di Eroe
        System.out.println(getNome() + " recupera energia.");
    }
}
