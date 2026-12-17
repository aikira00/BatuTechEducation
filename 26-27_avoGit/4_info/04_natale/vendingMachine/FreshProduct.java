package vendingMachine;

// passo 5 (bonus): un prodotto che scade
public class FreshProduct extends Product {
    private int daysLeft;   // giorni alla scadenza

    public FreshProduct(String name, int price, int pieces, int daysLeft) {
        super(name, price, pieces);
        if (daysLeft >= 0) {
            this.daysLeft = daysLeft;
        } else {
            System.out.println(name + ": giorni non validi, metto 0");
            this.daysLeft = 0;
        }
    }

    public void nextDay() {
        if (daysLeft > 0) {
            daysLeft = daysLeft - 1;
        }
    }

    public boolean isExpired() {
        return daysLeft == 0;
    }

    // scaduto: non si vende
    @Override
    public boolean sellOne() {
        if (isExpired()) {
            return false;
        }
        return super.sellOne();
    }

    @Override
    public String toString() {
        return super.toString() + ", scade fra " + daysLeft + " giorni";
    }
}
