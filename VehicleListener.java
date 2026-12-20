package cl.facumc.vehicles;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.Input;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInputEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class VehicleListener implements Listener {

    private final FacuVehicles plugin;
    private final Map<UUID, Input> inputsActivos = new HashMap<>();

    public VehicleListener(FacuVehicles plugin) {
        this.plugin = plugin;
        iniciarBucleMovimiento();
    }

    @EventHandler
    public void alColocarVehiculo(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = event.getItem();
        if (item == null || !item.hasItemMeta()) return;

        PersistentDataContainer pdc = item.getItemMeta().getPersistentDataContainer();
        String id = pdc.get(new NamespacedKey(plugin, "vehicle_id"), PersistentDataType.STRING);
        if (id == null) return;

        event.setCancelled(true);
        Player player = event.getPlayer();
        if (!player.hasPermission("facuvehicles.usar")) {
            player.sendMessage(plugin.getMensaje("sin_permiso"));
            return;
        }

        VehicleData data = plugin.getVehiculos().get(id);
        if (data == null || event.getClickedBlock() == null) return;

        double gasolina = pdc.getOrDefault(new NamespacedKey(plugin, "vehicle_fuel"), PersistentDataType.DOUBLE, 100.0);
        Location spawnLoc = event.getClickedBlock().getRelative(event.getBlockFace()).getLocation().add(0.5, 0.0, 0.5);
        spawnLoc.setYaw(player.getLocation().getYaw());

        ArmorStand stand = (ArmorStand) spawnLoc.getWorld().spawnEntity(spawnLoc, EntityType.ARMOR_STAND);
        stand.setInvisible(true);
        stand.setBasePlate(false);
        stand.setArms(false);
        stand.setGravity(true);
        stand.setInvulnerable(true);

        ItemStack modelo = new ItemStack(data.getMaterial());
        var meta = modelo.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(data.getCustomModelData());
            modelo.setItemMeta(meta);
        }
        stand.getEquipment().setHelmet(modelo);

        PersistentDataContainer standPdc = stand.getPersistentDataContainer();
        standPdc.set(new NamespacedKey(plugin, "vehicle_id"), PersistentDataType.STRING, data.getId());
        standPdc.set(new NamespacedKey(plugin, "vehicle_owner"), PersistentDataType.STRING, player.getUniqueId().toString());
        standPdc.set(new NamespacedKey(plugin, "vehicle_owner_name"), PersistentDataType.STRING, player.getName());
        standPdc.set(new NamespacedKey(plugin, "vehicle_fuel"), PersistentDataType.DOUBLE, gasolina);

        item.setAmount(item.getAmount() - 1);
        player.sendMessage(plugin.getMensaje("vehiculo_colocado").replace("%vehiculo%", plugin.color(data.getNombre())));
    }

    @EventHandler
    public void alInteractuarVehiculo(PlayerInteractAtEntityEvent event) {
        Entity entidad = event.getRightClicked();
        if (!(entidad instanceof ArmorStand stand)) return;

        PersistentDataContainer pdc = stand.getPersistentDataContainer();
        String id = pdc.get(new NamespacedKey(plugin, "vehicle_id"), PersistentDataType.STRING);
        if (id == null) return;

        event.setCancelled(true);
        Player player = event.getPlayer();
        VehicleData data = plugin.getVehiculos().get(id);
        if (data == null) return;

        String ownerUuid = pdc.get(new NamespacedKey(plugin, "vehicle_owner"), PersistentDataType.STRING);
        String ownerName = pdc.getOrDefault(new NamespacedKey(plugin, "vehicle_owner_name"), PersistentDataType.STRING, "Desconocido");

        if (player.isSneaking()) {
            if (!player.getUniqueId().toString().equals(ownerUuid) && !player.hasPermission("facuvehicles.admin")) {
                player.sendMessage(plugin.getMensaje("no_es_dueno").replace("%dueno%", ownerName));
                return;
            }
            double gasolina = pdc.getOrDefault(new NamespacedKey(plugin, "vehicle_fuel"), PersistentDataType.DOUBLE, 100.0);
            player.getInventory().addItem(data.crearItem(plugin, gasolina));
            stand.remove();
            player.sendMessage(plugin.getMensaje("vehiculo_recogido").replace("%vehiculo%", plugin.color(data.getNombre())));
            return;
        }

        if (stand.getPassengers().isEmpty()) {
            stand.addPassenger(player);
        }
    }

    @EventHandler
    public void alPresionarTeclas(PlayerInputEvent event) {
        inputsActivos.put(event.getPlayer().getUniqueId(), event.getInput());
    }

    @EventHandler
    public void alClicEnMenu(InventoryClickEvent event) {
        if (!event.getView().getTitle().startsWith(plugin.color("&8Vehiculos (Pag."))) return;
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) return;
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta()) return;

        PersistentDataContainer pdc = clicked.getItemMeta().getPersistentDataContainer();
        if (pdc.has(new NamespacedKey(plugin, "menu_page"), PersistentDataType.INTEGER)) {
            int nextPage = pdc.get(new NamespacedKey(plugin, "menu_page"), PersistentDataType.INTEGER, 1) - 1;
            new VehicleCommand(plugin).abrirMenu(player, nextPage);
            return;
        }

        if (pdc.has(new NamespacedKey(plugin, "vehicle_id"), PersistentDataType.STRING)) {
            player.getInventory().addItem(clicked.clone());
            player.sendMessage(plugin.getMensaje("vehiculo_recibido").replace("%vehiculo%", clicked.getItemMeta().getDisplayName()));
        }
    }

      private void iniciarBucleMovimiento() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    if (!(player.getVehicle() instanceof ArmorStand stand)) continue;

                    PersistentDataContainer pdc = stand.getPersistentDataContainer();
                    String id = pdc.get(new NamespacedKey(plugin, "vehicle_id"), PersistentDataType.STRING);
                    if (id == null) continue;

                    VehicleData data = plugin.getVehiculos().get(id);
                    if (data == null) continue;

                    Input input = inputsActivos.get(player.getUniqueId());
                    double gasolina = pdc.getOrDefault(new NamespacedKey(plugin, "vehicle_fuel"), PersistentDataType.DOUBLE, 100.0);

                    if (data.isUsaGasolina() && gasolina <= 0.0) {
                        player.spigot().sendMessage(ChatMessageType.ACTION_BAR,
                                new TextComponent(plugin.color("&cSin gasolina &8| &7Usa &e/vehiculo gasolina")));
                        continue;
                    }

                    stand.setRotation(player.getLocation().getYaw(), 0);
                    Vector direccion = player.getLocation().getDirection().setY(0).normalize();
                    Vector lateral = new Vector(-direccion.getZ(), 0, direccion.getX());
                    Vector movimiento = new Vector(0, 0, 0);

                    boolean moviendo = false;
                    if (input != null) {
                        if (input.isForward()) {
                            movimiento.add(direccion.clone().multiply(data.getVelocidad()));
                            moviendo = true;
                        }
                        if (input.isBackward()) {
                            movimiento.add(direccion.clone().multiply(-data.getVelocidad() * 0.5));
                            moviendo = true;
                        }
                        if (input.isLeft()) {
                            movimiento.add(lateral.clone().multiply(-data.getVelocidad() * 0.4));
                            moviendo = true;
                        }
                        if (input.isRight()) {
                            movimiento.add(lateral.clone().multiply(data.getVelocidad() * 0.4));
                            moviendo = true;
                        }

                        if (data.isVuela()) {
                            stand.setGravity(false);
                            if (input.isJump()) {
                                movimiento.setY(0.35);
                                moviendo = true;
                            } else if (input.isSneak()) {
                                movimiento.setY(-0.35);
                                moviendo = true;
                            }
                        } else {
                            stand.setGravity(true);
                            if (moviendo) {
                                Location frente = stand.getLocation().add(direccion.clone().multiply(0.9));
                                Block bloqueFrente = frente.getBlock();
                                Block bloqueArriba = frente.clone().add(0, 1, 0).getBlock();
                                if (bloqueFrente.getType().isSolid() && !bloqueArriba.getType().isSolid()) {
                                    movimiento.setY(0.45);
                                }
                            }
                        }
                    }

                    if (moviendo) {
                        if (!data.isVuela() && stand.isOnGround() && movimiento.getY() == 0) {
                            movimiento.setY(-0.08);
                        }
                        stand.setVelocity(movimiento);

                        if (data.isUsaGasolina()) {
                            gasolina = Math.max(0.0, gasolina - 0.015);
                            pdc.set(new NamespacedKey(plugin, "vehicle_fuel"), PersistentDataType.DOUBLE, gasolina);
                        }
                    }

                    String estadoGas = data.isUsaGasolina() ? "&eGasolina: &f" + String.format("%.1f", gasolina) + "%" : "&aIlimitada";
                    player.spigot().sendMessage(ChatMessageType.ACTION_BAR,
                            new TextComponent(plugin.color(data.getNombre() + " &8| " + estadoGas)));
                }
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }
}
