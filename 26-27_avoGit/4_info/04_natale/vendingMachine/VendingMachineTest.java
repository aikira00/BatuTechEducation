package vendingMachine;

// passi 2, 3 e 4
public class VendingMachineTest {
    public static void main(String[] args) {
        System.out.println("--- Passo 2: i prodotti ---");
        Product chips = new Product("Patatine", 150, 2);
        Product water = new Product("Acqua", 0, 5);
        Product wafer = new Product("Wafer", 120, -3);
        System.out.println(chips);
        System.out.println(water);
        System.out.println(wafer);
        Product moreChips = new Product("Patatine", 200, 3);
        System.out.println(chips == moreChips);
        System.out.println(chips.equals(moreChips));

        System.out.println("--- Passo 3: il distributore ---");
        VendingMachine vm = new VendingMachine();
        vm.load(chips);
        vm.load(water);
        vm.load(wafer);
        vm.load(moreChips);
        vm.load(new Product("Succo", 180, 4));
        vm.load(new Product("Caramelle", 80, 10));
        System.out.println(vm);
        vm.sell("Patatine", 200);
        vm.sell("Patatine", 100);
        vm.sell("Wafer", 200);
        vm.sell("Cioccolato", 200);
        vm.sell("Acqua", 100);
        System.out.println(vm);

        System.out.println("--- Passo 4: il riferimento e la copia ---");
        Product p = vm.getProduct("Succo");
        p.sellOne();
        p.sellOne();
        System.out.println(vm);
        Product q = vm.getProductCopy("Acqua");
        q.sellOne();
        q.sellOne();
        System.out.println(q);
        System.out.println(vm);
    }
}
