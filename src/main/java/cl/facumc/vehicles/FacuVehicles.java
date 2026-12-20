package cl.facumc.vehicles;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;

public class FacuVehicles extends JavaPlugin {

    private File vehiclesFile;
    private FileConfiguration vehiclesConfig;
    private final Map<String, VehicleData> vehiculos = new LinkedHashMap<>();

    @Override
    public void onEnable() {
        cargarConfiguracion();
        getCommand("vehiculo").setExecutor(new VehicleCommand(this));
        getCommand("vehiculo").setTabCompleter(new VehicleCommand(this));
        getServer().getPluginManager().registerEvents(new VehicleListener(this), this);
        getLogger().info("FacuVehicles habilitado correctamente para Paper 26.3!");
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
                Material mat = Material.matchMaterial(sec.getString(key + ".material", "DIAMOND_HOE"));
                if (mat == null) mat = Material.DIAMOND_HOE;
                int cmd = sec.getInt(key + ".custom_model_data", 1001);
                double vel = sec.getDouble(key + ".velocidad", 0.5);
                boolean vuela = sec.getBoolean(key + ".vuela", false);
                boolean gas = sec.getBoolean(key + ".usa_gasolina", true);

                vehiculos.put(key.toLowerCase(), new VehicleData(key.toLowerCase(), nombre, mat, cmd, vel, vuela, gas));
            }
        }
    }

    public String getMensaje(String ruta) {
        String prefijo = vehiclesConfig.getString("mensajes.prefijo", "&8[&6FacuVehicles&8] &r");
        String msg = vehiclesConfig.getString("mensajes." + ruta, "&cMensaje no encontrado: " + ruta);
        return color(prefijo + msg);
    }

    public String color(String texto) {
        return ChatColor.translateAlternateColorCodes('&', texto);
    }

    public Map<String, VehicleData> getVehiculos() {
        return vehiculos;
    }

    public FileConfiguration getVehiclesConfig() {
        return vehiclesConfig;
    }

    public void guardarVehiclesConfig() {
        try {
            vehiclesConfig.save(vehiclesFile);
        } catch (Exception e) {
            getLogger().severe("No se pudo guardar vehicles.yml: " + e.getMessage());
        }
    }
}
