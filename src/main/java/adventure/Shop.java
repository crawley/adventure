package adventure;

import java.util.List;

import adventure.actions.Grammar;

public class Shop extends Location {
    
    private Person shopKeeper;

    public Shop(LocationType type, String label, String name, String abbrev, String description, long flags,
            Category base, List<Trigger> triggers, PropertySet properties) {
        super(type, label, name, abbrev, description, flags, base, triggers, properties);
    }

    @Override
    public void describe() {
        boolean firstItem = true;
        if (getDescription() != null) {
            System.out.println(Grammar.capitalize(getDescription()));
        }
        
        for (Item item: getItems()) {
            if (!item.isHidden()) {
                if (firstItem) {
                    System.out.println("You can see the following items: ");
                    firstItem = false;
                }
                System.out.println(
                        "  " + item.getAbbrev() + ": " + item.getName());
            }
        }
        
        System.out.println("A notice lists the following items for sale: ");
        for (Item item: itemsForSale()) {
            Property prop = item.getProperty("cost");
            System.out.println("  " + item.getAbbrev() + ": " 
                    + item.getName() + " - price " + prop.stringValue());
        }
    }
    
    public List<Item> itemsForSale() {
        return getItems().stream()
                .filter(i -> i.isHidden())
                .filter(i -> i.getProperty("cost") != null)
                .toList();
    }

    public Person getShopKeeper() {
        return shopKeeper;
    }

    public void setShopKeeper(Person shopKeeper) {
        this.shopKeeper = shopKeeper;
    }
}
