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
    private final double precio;
    private final double velocidad;
    private final boolean vuela;
    private final boolean usaGasolina;
    private final double consumoGasolina;
    private final String tipoModelo;
    private final Material bloqueColor;

    public VehicleData(String id, String nombre, Material material, int customModelData,
                       double precio, double velocidad, boolean vuela, boolean usaGasolina,
                       double consumoGasolina, String tipoModelo, Material bloqueColor) {
        this.id = id;
        this.nombre = nombre;
        this.material = material;
        this.customModelData = customModelData;
        this.precio = precio;
        this.velocidad = velocidad;
        this.vuela = vuela;
        this.usaGasolina = usaGasolina;
        this.consumoGasolina = consumoGasolina;
        this.tipoModelo = tipoModelo;
        this.bloqueColor = bloqueColor;
    }

        public ItemStack crearItem(FacuVehicles plugin, double gasolina) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(plugin.color(nombre));
            if (customModelData > 0) {
                meta.setCustomModelData(customModelData);
            }
            String simbolo = plugin.getVehiclesConfig().getString("configuracion.simbolo_moneda", "$");
            List<String> lore = new ArrayList<>();
            lore.add(plugin.color("&7Tipo: " + (vuela ? "&bAereo (Vuelo)" : "&aTerrestre")));
            lore.add(plugin.color("&7Velocidad: &f" + (int) (velocidad * 100) + " km/h"));
            lore.add(plugin.color("&7Precio: &e" + simbolo + String.format("%.0f", precio)));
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
    public double getPrecio() { return precio; }
    public double getVelocidad() { return velocidad; }
    public boolean isVuela() { return vuela; }
    public boolean isUsaGasolina() { return usaGasolina; }
    public double getConsumoGasolina() { return consumoGasolina; }
    public String getTipoModelo() { return tipoModelo; }
    public Material getBloqueColor() { return bloqueColor; }
}
