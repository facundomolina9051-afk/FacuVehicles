package cl.facumc.vehicles;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

public class VehicleModelBuilder {

    public static void construirModelo(FacuVehicles plugin, ArmorStand base, VehicleData data) {
        String uuidStr = base.getUniqueId().toString();
        NamespacedKey keyParent = new NamespacedKey(plugin, "parent_vehicle");
        NamespacedKey keyOffset = new NamespacedKey(plugin, "part_offset");
        NamespacedKey keyRotor = new NamespacedKey(plugin, "is_rotor");

        Material color = data.getBloqueColor();
        String tipo = data.getTipoModelo();

        switch (tipo) {
            case "CARRERA":
                // Chasis bajo deportivo + ruedas + alerón trasero
                crearPieza(base, color, 0f, 0.25f, 0f, 1.3f, 0.35f, 2.5f, keyParent, keyOffset, keyRotor, uuidStr, false);
                crearPieza(base, Material.BLACK_STAINED_GLASS, 0f, 0.60f, -0.1f, 1.0f, 0.32f, 1.1f, keyParent, keyOffset, keyRotor, uuidStr, false);
                crearPieza(base, color, 0f, 0.72f, -1.15f, 1.35f, 0.12f, 0.30f, keyParent, keyOffset, keyRotor, uuidStr, false);
                crearRuedas(base, 0.72f, 0.85f, keyParent, keyOffset, keyRotor, uuidStr);
                break;

            case "MOTO":
                // Cuerpo estrecho, ruedas delantera/trasera y manubrio
                crearPieza(base, color, 0f, 0.42f, 0f, 0.45f, 0.35f, 1.5f, keyParent, keyOffset, keyRotor, uuidStr, false);
                crearPieza(base, Material.BLACK_CONCRETE, 0f, 0.25f, 0.65f, 0.25f, 0.50f, 0.50f, keyParent, keyOffset, keyRotor, uuidStr, false);
                crearPieza(base, Material.BLACK_CONCRETE, 0f, 0.25f, -0.65f, 0.25f, 0.50f, 0.50f, keyParent, keyOffset, keyRotor, uuidStr, false);
                crearPieza(base, Material.IRON_BLOCK, 0f, 0.82f, 0.45f, 0.85f, 0.10f, 0.12f, keyParent, keyOffset, keyRotor, uuidStr, false);
                break;

            case "HELICOPTERO":
                // Fuselaje, cabina de cristal, cola y hélice superior giratoria
                crearPieza(base, color, 0f, 0.55f, -0.2f, 1.4f, 0.95f, 2.2f, keyParent, keyOffset, keyRotor, uuidStr, false);
                crearPieza(base, Material.TINTED_GLASS, 0f, 0.65f, 0.85f, 1.2f, 0.80f, 0.8f, keyParent, keyOffset, keyRotor, uuidStr, false);
                crearPieza(base, color, 0f, 0.75f, -1.8f, 0.40f, 0.40f, 1.8f, keyParent, keyOffset, keyRotor, uuidStr, false);
                crearPieza(base, Material.IRON_BLOCK, 0f, 1.65f, -0.1f, 3.6f, 0.08f, 0.28f, keyParent, keyOffset, keyRotor, uuidStr, true);
                break;

            case "AVION":
                // Fuselaje largo, alas extendidas, cola y hélice frontal giratoria
                crearPieza(base, color, 0f, 0.55f, 0f, 1.1f, 0.80f, 3.2f, keyParent, keyOffset, keyRotor, uuidStr, false);
                crearPieza(base, Material.LIGHT_BLUE_STAINED_GLASS, 0f, 0.95f, 0.3f, 0.85f, 0.40f, 1.0f, keyParent, keyOffset, keyRotor, uuidStr, false);
                crearPieza(base, color, 0f, 0.60f, 0.2f, 4.2f, 0.14f, 1.0f, keyParent, keyOffset, keyRotor, uuidStr, false);
                crearPieza(base, color, 0f, 0.95f, -1.4f, 0.18f, 0.85f, 0.6f, keyParent, keyOffset, keyRotor, uuidStr, false);
                crearPieza(base, Material.IRON_BLOCK, 0f, 0.55f, 1.68f, 1.4f, 0.16f, 0.10f, keyParent, keyOffset, keyRotor, uuidStr, true);
                break;

            default: // AUTO (Sedán)
                crearPieza(base, color, 0f, 0.35f, 0f, 1.4f, 0.50f, 2.4f, keyParent, keyOffset, keyRotor, uuidStr, false);
                crearPieza(base, Material.BLACK_STAINED_GLASS, 0f, 0.80f, -0.1f, 1.2f, 0.45f, 1.3f, keyParent, keyOffset, keyRotor, uuidStr, false);
                crearRuedas(base, 0.75f, 0.80f, keyParent, keyOffset, keyRotor, uuidStr);
                break;
        }
    }

    private static void crearRuedas(ArmorStand base, float ancho, float largo,
                                    NamespacedKey keyParent, NamespacedKey keyOffset, NamespacedKey keyRotor, String uuidStr) {
        crearPieza(base, Material.BLACK_CONCRETE, ancho, 0.22f, largo, 0.25f, 0.45f, 0.45f, keyParent, keyOffset, keyRotor, uuidStr, false);
        crearPieza(base, Material.BLACK_CONCRETE, -ancho, 0.22f, largo, 0.25f, 0.45f, 0.45f, keyParent, keyOffset, keyRotor, uuidStr, false);
        crearPieza(base, Material.BLACK_CONCRETE, ancho, 0.22f, -largo, 0.25f, 0.45f, 0.45f, keyParent, keyOffset, keyRotor, uuidStr, false);
        crearPieza(base, Material.BLACK_CONCRETE, -ancho, 0.22f, -largo, 0.25f, 0.45f, 0.45f, keyParent, keyOffset, keyRotor, uuidStr, false);
    }

    private static void crearPieza(ArmorStand base, Material mat, float ox, float oy, float oz,
                                   float sx, float sy, float sz,
                                   NamespacedKey keyParent, NamespacedKey keyOffset, NamespacedKey keyRotor,
                                   String uuidStr, boolean esRotor) {
        World world = base.getWorld();
        BlockDisplay display = (BlockDisplay) world.spawnEntity(base.getLocation(), EntityType.BLOCK_DISPLAY);
        display.setBlock(mat.createBlockData());
        display.setTeleportDuration(1);

        Transformation trans = new Transformation(
                new Vector3f(-sx / 2f, 0f, -sz / 2f),
                new AxisAngle4f(0f, 0f, 1f, 0f),
                new Vector3f(sx, sy, sz),
                new AxisAngle4f(0f, 0f, 1f, 0f)
        );
        display.setTransformation(trans);

        display.getPersistentDataContainer().set(keyParent, PersistentDataType.STRING, uuidStr);
        display.getPersistentDataContainer().set(keyOffset, PersistentDataType.STRING, ox + "," + oy + "," + oz);
        if (esRotor) {
            display.getPersistentDataContainer().set(keyRotor, PersistentDataType.BYTE, (byte) 1);
        }
    }

    public static void actualizarPiezas(FacuVehicles plugin, ArmorStand base, float anguloRotor) {
        String uuidStr = base.getUniqueId().toString();
        NamespacedKey keyParent = new NamespacedKey(plugin, "parent_vehicle");
        NamespacedKey keyOffset = new NamespacedKey(plugin, "part_offset");
        NamespacedKey keyRotor = new NamespacedKey(plugin, "is_rotor");

        Location loc = base.getLocation();
        double rad = Math.toRadians(loc.getYaw());
        double sin = Math.sin(rad);
        double cos = Math.cos(rad);

        for (Entity e : base.getNearbyEntities(8, 8, 8)) {
            if (!(e instanceof BlockDisplay display)) continue;
            String parent = display.getPersistentDataContainer().get(keyParent, PersistentDataType.STRING);
            if (!uuidStr.equals(parent)) continue;

            String offStr = display.getPersistentDataContainer().get(keyOffset, PersistentDataType.STRING);
            if (offStr == null) continue;
            String[] parts = offStr.split(",");
            double ox = Double.parseDouble(parts[0]);
            double oy = Double.parseDouble(parts[1]);
            double oz = Double.parseDouble(parts[2]);

            double rx = ox * cos - oz * sin;
            double rz = ox * sin + oz * cos;

            Location target = loc.clone().add(rx, oy, rz);
            if (display.getPersistentDataContainer().has(keyRotor, PersistentDataType.BYTE)) {
                target.setYaw(loc.getYaw() + anguloRotor);
            } else {
                target.setYaw(loc.getYaw());
            }
            target.setPitch(0f);
            display.teleport(target);
        }
    }

    public static void eliminarPiezas(FacuVehicles plugin, ArmorStand base) {
        String uuidStr = base.getUniqueId().toString();
        NamespacedKey keyParent = new NamespacedKey(plugin, "parent_vehicle");

        for (Entity e : base.getNearbyEntities(8, 8, 8)) {
            if (e instanceof BlockDisplay display) {
                String parent = display.getPersistentDataContainer().get(keyParent, PersistentDataType.STRING);
                if (uuidStr.equals(parent)) {
                    display.remove();
                }
            }
        }
    }
}
