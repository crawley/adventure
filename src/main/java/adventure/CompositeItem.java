package adventure;

import java.util.List;

public class CompositeItem extends Item {
    
    private final EntityList<Item> contents;
    private final ItemKind kind;

    public CompositeItem(String label, String name, String abbrev, 
            String description, long flags, Category base,
            List<Trigger> triggers, PropertySet properties,
            ItemKind kind) {
        super(label, name, abbrev, description, flags, 
                base, triggers, properties);
        contents = new EntityList<>(label + "contents");
        this.kind = kind;
    }

    public List<Item> getContents() {
        return contents;
    }

    public ItemKind getKind() {
        return kind;
    }

    public void addItem(Item item) {
        contents.add(item);
    }

    public void addAllItems(List<Item> items) {
        contents.addAll(items);
    }

    public void removeItem(Item item) {
        contents.remove(item);
    }
    
    public Coins getCoins() {
        return contents.stream()
                .filter(i -> i instanceof Coins)
                .map(i -> ((Coins) i))
                .findFirst().orElse(null);
    }
    
    public boolean isPurse() {
        return getCoins() != null;
    }
    
    public CompositeItem getPurse() {
        for (Item item: contents) {
            if (item.isPurse()) {
                return (CompositeItem) item;
            }
        }
        return null;
    }
}
