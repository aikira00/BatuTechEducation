package vendingMachine;

public class VendingMachine {
    private static final int MAX_PRODUCTS = 4;

    private Product[] products;
    private int count;
    private int cash;       // incasso, in centesimi

    public VendingMachine() {
        this.products = new Product[MAX_PRODUCTS];
        this.count = 0;
        this.cash = 0;
    }

    // se il prodotto c'è già, aggiunge i pezzi a quello che c'è
    public void load(Product p) {
        for (int i = 0; i < count; i++) {
            if (products[i].equals(p)) {
                products[i].refill(p.getPieces());
                System.out.println("Aggiungo " + p.getPieces() + " pezzi a " + p.getName());
                return;
            }
        }
        if (count == MAX_PRODUCTS) {
            System.out.println("Distributore pieno: " + p.getName() + " resta fuori");
        } else {
            products[count] = p;
            count = count + 1;
            System.out.println("Carico " + p.getName());
        }
    }

    public void sell(String name, int coins) {
        Product p = find(name);
        if (p == null) {
            System.out.println(name + ": non c'è");
        } else if (coins < p.getPrice()) {
            System.out.println(name + ": costa " + p.getPrice() + " cent, ne hai messi " + coins);
        } else if (p.sellOne()) {
            cash = cash + p.getPrice();
            System.out.println("Ecco " + name + ", resto " + (coins - p.getPrice()) + " cent");
        } else {
            System.out.println(name + ": non disponibile, ti restituisco " + coins + " cent");
        }
    }

    // passo 4, prima versione: restituisce il riferimento
    public Product getProduct(String name) {
        return find(name);
    }

    // passo 4, seconda versione: restituisce una copia
    public Product getProductCopy(String name) {
        Product p = find(name);
        if (p == null) {
            return null;
        }
        return new Product(p.getName(), p.getPrice(), p.getPieces());
    }

    public int getCash() {
        return cash;
    }

    private Product find(String name) {
        for (int i = 0; i < count; i++) {
            if (products[i].getName().equals(name)) {
                return products[i];
            }
        }
        return null;
    }

    @Override
    public String toString() {
        String s = "Distributore, incasso " + cash + " cent";
        for (int i = 0; i < count; i++) {
            s = s + "\n  " + products[i];
        }
        return s;
    }
}
