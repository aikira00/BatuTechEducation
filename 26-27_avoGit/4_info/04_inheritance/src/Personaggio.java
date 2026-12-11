// SUPERCLASSE
public class Personaggio {
    private String nome;          // 1. Attributo private

    public Personaggio(String nome) { // 2. Costruttore con parametri
        this.nome = nome;
    }

    public String getNome() {     // 3. Getter pubblico
        return nome;
    }

    public void saluta() {        // 4. Metodo ereditato senza modifiche
        System.out.println("Ciao!");
    }

    public void attacca() {       // 5. Metodo che verrà riscritto (override)
        System.out.println(nome + " sferra un colpo base.");
    }
}
