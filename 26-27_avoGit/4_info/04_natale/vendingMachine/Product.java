package vendingMachine;

public class Product {
    private String name;
    private int price;      // in centesimi
    private int pieces;

    public Product(String name, int price, int pieces) {
        this.name = name;
        if (price > 0) {
            this.price = price;
        } else {
            System.out.println(name + ": prezzo non valido, metto 100");
            this.price = 100;
        }
        if (pieces >= 0) {
            this.pieces = pieces;
        } else {
            System.out.println(name + ": pezzi non validi, metto 0");
            this.pieces = 0;
        }
    }

    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }

    public int getPieces() {
        return pieces;
    }

    // toglie un pezzo, se c'è
    public boolean sellOne() {
        if (pieces > 0) {
            pieces = pieces - 1;
            return true;
        }
        return false;
    }

    public void refill(int amount) {
        if (amount > 0) {
            pieces = pieces + amount;
        } else {
            System.out.println(name + ": quantità non valida");
        }
    }

    @Override
    public String toString() {
        return name + ": " + price + " cent, " + pieces + " pezzi";
    }

    // due prodotti sono uguali se hanno lo stesso nome
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;                 // stesso oggetto
        }
        if (!(other instanceof Product)) {
            return false;                // null o di un'altra classe
        }
        Product o = (Product) other;
        return name.equals(o.name);
    }
}
