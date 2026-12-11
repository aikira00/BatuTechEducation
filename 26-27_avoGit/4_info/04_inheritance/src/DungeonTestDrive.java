/*
TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
 click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
*/
/*Quando il tipo del riferimento a sinistra dell' = è diverso dal tipo dell'oggetto creato con new a destra,
intervengono due attori in momenti diversi: il compilatore controlla se la chiamata è legale
guardando il riferimento a sinistra; la JVM a runtime esegue il codice guardando l'oggetto reale a
destra.*/

public class DungeonTestDrive {
    public static void main(String[] args) {
// Riferimento (sinistra): Personaggio | Oggetto reale (destra): Eroe
        Personaggio p = new Eroe("Artù", "Excalibur");
// 1. COMPILA? Sì, perché Personaggio ha il metodo attacca().
// COSA PARTE A RUNTIME? La versione di Eroe ("vince il più basso
       // nell'albero")!
        p.attacca();
// Output:
// Pronto alla battaglia!
// Artù sferra un colpo base.
// Artù colpisce con Excalibur!
// 2. COMPILA? NO! Il compilatore guarda a sinistra (Personaggio),
// che non conosce il metodo usaPozione().
// p.usaPozione(); --> error: cannot find symbol
// 3. DOWNCASTING: promettiamo al compilatore che p è davvero un Eroe
        if (p instanceof Eroe e) {
            e.usaPozione(); // Ora compila ed esegue: "Artù recupera energia."


        }
    }
}