package cl.facumc.vehicles;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

public class FacuVehicles extends JavaPlugin {

    private File vehiclesFile;
    private FileConfiguration vehiclesConfig;
    private final Map<String, VehicleData> vehiculos = new LinkedHashMap<>();
    private Economy economy = null;

    @Override
    public void onEnable() {
        cargarConfiguracion();
        setupEconomy();
        VehicleCommand cmd = new VehicleCommand(this);
        if (getCommand("vehiculo") != null) {
            getCommand("vehiculo").setExecutor(cmd);
            getCommand("vehiculo").setTabCompleter(cmd);
        }
        getServer().getPluginManager().registerEvents(new VehicleListener(this), this);
        getLogger().info("FacuVehicles habilitado con " + vehiculos.size() + " vehiculos para Paper 26.3!");
    }

    private void setupEconomy() {
        if (!vehiclesConfig.getBoolean("configuracion.usar_economia_vault", true)) return;
        if (getServer().getPluginManager().getPlugin("Vault") == null) return;
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp != null) {
            economy = rsp.getProvider();
        }
    }

       public void cargarConfiguracion() {
        vehiclesFile = new File(getDataFolder(), "vehicles.yml");
        if (!vehiclesFile.exists()) {
            saveResource("vehicles.yml", false);
        }
        vehiclesConfig = YamlConfiguration.loadConfiguration(vehiclesFile);
        vehiculos.clear();

        ConfigurationSection sec = vehiclesConfig.getConfigurationSection("vehiculos");
        if (sec != null) {
            for (String key : sec.getKeys(false)) {
                String nombre = sec.getString(key + ".nombre", key);
                Material mat = Material.matchMaterial(sec.getString(key + ".material", "MINECART"));
                if (mat == null) mat = Material.MINECART;

                int cmd = sec.getInt(key + ".custom_model_data", 0);
                double precio = sec.getDouble(key + ".precio", 10000.0);
                double vel = sec.getDouble(key + ".velocidad", 0.7);
                boolean vuela = sec.getBoolean(key + ".vuela", false);
                boolean gas = sec.getBoolean(key + ".usa_gasolina", true);
                double consumo = sec.getDouble(key + ".consumo_gasolina", 0.20);
                String tipoModelo = sec.getString(key + ".tipo_modelo", vuela ? "AVION" : "AUTO").toUpperCase();
                Material bloqueColor = Material.matchMaterial(sec.getString(key + ".bloque_color", "RED_CONCRETE"));
                if (bloqueColor == null) bloqueColor = Material.RED_CONCRETE;

                vehiculos.put(key.toLowerCase(), new VehicleData(
                        key.toLowerCase(), nombre, mat, cmd, precio, vel, vuela, gas, consumo, tipoModelo, bloqueColor
                ));
            }
        }
    }

    public ItemStack crearBidonGasolina() {
        String path = "configuracion.gasolina.bidon.";
        Material mat = Material.matchMaterial(vehiclesConfig.getString(path + "material", "BLAZE_ROD"));
        if (mat == null) mat = Material.BLAZE_ROD;

        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(color(vehiclesConfig.getString(path + "nombre", "&6Bidon de Gasolina &7(+25%)")));
            double recarga = vehiclesConfig.getDouble(path + "cantidad_recarga", 25.0);
            meta.setLore(Arrays.asList(
                    color("&7Recarga &e+" + String.format("%.0f", recarga) + "% &7de combustible."),
                    color("&eHaz clic derecho sobre tu vehiculo.")
            ));
            meta.getPersistentDataContainer().set(new NamespacedKey(this, "is_fuel_can"), PersistentDataType.BYTE, (byte) 1);
            item.setItemMeta(meta);
        }
        return item;
    }

    public String getMensaje(String ruta) {
        String prefijo = vehiclesConfig.getString("mensajes.prefijo", "&8[&6FacuVehicles&8] &r");
        String msg = vehiclesConfig.getString("mensajes." + ruta, "&cMensaje no encontrado: " + ruta);
        return color(prefijo + msg);
    }

    public String color(String texto) {
        return ChatColor.translateAlternateColorCodes('&', texto);
    }

    public Map<String, VehicleData> getVehiculos() { return vehiculos; }
    public FileConfiguration getVehiclesConfig() { return vehiclesConfig; }
    public Economy getEconomy() { return economy; }

    public void guardarVehiclesConfig() {
        try {
            vehiclesConfig.save(vehiclesFile);
        } catch (Exception e) {
            getLogger().severe("No se pudo guardar vehicles.yml: " + e.getMessage());
        }
    }
}
