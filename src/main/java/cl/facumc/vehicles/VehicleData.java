package cl.facumc.vehicles;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

public class VehicleData {
    private final String id;
    private final String nombre;
    private final Material material;
    private final int customModelData;
    private final double velocidad;
    private final boolean vuela;
    private final boolean usaGasolina;

    public VehicleData(String id, String nombre, Material material, int customModelData, double velocidad, boolean vuela, boolean usaGasolina) {
        this.id = id;
        this.nombre = nombre;
        this.material = material;
        this.customModelData = customModelData;
        this.velocidad = velocidad;
        this.vuela = vuela;
        this.usaGasolina = usaGasolina;
    }

    public ItemStack crearItem(FacuVehicles plugin, double gasolina) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(plugin.color(nombre));
            meta.setCustomModelData(customModelData);
            List<String> lore = new ArrayList<>();
            lore.add(plugin.color("&7Tipo: " + (vuela ? "&bAereo (Vuelo)" : "&aTerrestre")));
            lore.add(plugin.color("&7Velocidad: &f" + (int) (velocidad * 100) + " km/h"));
            if (usaGasolina) {
                lore.add(plugin.color("&7Gasolina: &e" + String.format("%.1f", gasolina) + "%"));
            }
            lore.add("");
            lore.add(plugin.color("&eClic derecho en el suelo para colocar"));
            meta.setLore(lore);

            meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "vehicle_id"), PersistentDataType.STRING, id);
            meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "vehicle_fuel"), PersistentDataType.DOUBLE, gasolina);
            item.setItemMeta(meta);
        }
        return item;
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public Material getMaterial() { return material; }
    public int getCustomModelData() { return customModelData; }
    public double getVelocidad() { return velocidad; }
    public boolean isVuela() { return vuela; }
    public boolean isUsaGasolina() { return usaGasolina; }
}
