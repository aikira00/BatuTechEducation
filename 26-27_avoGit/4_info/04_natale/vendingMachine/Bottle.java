package vendingMachine;

// passo 1: classe data, da leggere (non da scrivere)
public class Bottle {
    private int ml;

    public Bottle(int ml) {
        this.ml = ml;
    }

    public int getMl() {
        return ml;
    }

    public void drink(int sip) {
        ml = ml - sip;
    }

    public void fill(int amount) {
        ml = ml + amount;
    }

    public void pourInto(Bottle other, int amount) {
        ml = ml - amount;
        other.fill(amount);
        // PUNTO 2
    }
}
