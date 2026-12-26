package adventure;
import java.util.ArrayList;
import java.util.List;

public class LocationCategory extends Category {
    
    private final List<Vista> vistas;

    public LocationCategory(String label, LocationCategory base, long flags, List<Trigger> triggers,
            PropertySet properties) {
        super(Category.Kind.LOCATION, label, base, flags, triggers, properties);
        this.vistas = new ArrayList<>();
    }

    public List<Vista> getAllVistas() {
        return vistas;
    }
    
    public void addVista(Vista newVista) {
        Location.addVista(vistas, newVista);
    }
}
