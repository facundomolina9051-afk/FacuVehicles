package cl.facumc.vehicles;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class VehicleCommand implements CommandExecutor, TabCompleter {

    private final FacuVehicles plugin;

    public VehicleCommand(FacuVehicles plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            enviarAyuda(sender);
            return true;
        }

        String sub = args[0].toLowerCase();

        switch (sub) {
            case "menu":
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("Solo jugadores pueden abrir el menu.");
                    return true;
                }
                if (!player.hasPermission("facuvehicles.admin")) {
                    player.sendMessage(plugin.getMensaje("sin_permiso"));
                    return true;
                }
                int pagina = 0;
                if (args.length >= 2) {
                    try { pagina = Math.max(0, Integer.parseInt(args[1]) - 1); } catch (NumberFormatException ignored) {}
                }
                abrirMenu(player, pagina);
                return true;

            case "dar":
            case "give":
                if (!sender.hasPermission("facuvehicles.admin")) {
                    sender.sendMessage(plugin.getMensaje("sin_permiso"));
                    return true;
                }
                if (args.length < 3) {
                    sender.sendMessage(plugin.color("&cUso: /vehiculo dar <jugador> <id_vehiculo>"));
                    return true;
                }
                Player objetivo = Bukkit.getPlayer(args[1]);
                if (objetivo == null) {
                    sender.sendMessage(plugin.color("&cEse jugador no esta conectado."));
                    return true;
                }
                VehicleData data = plugin.getVehiculos().get(args[2].toLowerCase());
                if (data == null) {
                    sender.sendMessage(plugin.color("&cVehiculo no encontrado. Revisa vehicles.yml."));
                    return true;
                }
                objetivo.getInventory().addItem(data.crearItem(plugin, 100.0));
                sender.sendMessage(plugin.getMensaje("vehiculo_entregado")
                        .replace("%vehiculo%", plugin.color(data.getNombre()))
                        .replace("%jugador%", objetivo.getName()));
                objetivo.sendMessage(plugin.getMensaje("vehiculo_recibido")
                        .replace("%vehiculo%", plugin.color(data.getNombre())));
                return true;

                            case "gasolina":
            case "fuel":
                if (!(sender instanceof Player player)) return true;
                if (!player.hasPermission("facuvehicles.admin")) {
                    player.sendMessage(plugin.getMensaje("sin_permiso"));
                    return true;
                }
                if (player.getVehicle() instanceof ArmorStand stand) {
                    PersistentDataContainer pdc = stand.getPersistentDataContainer();
                    if (pdc.has(new NamespacedKey(plugin, "vehicle_id"), PersistentDataType.STRING)) {
                        pdc.set(new NamespacedKey(plugin, "vehicle_fuel"), PersistentDataType.DOUBLE, 100.0);
                        player.sendMessage(plugin.getMensaje("gasolina_recargada"));
                        return true;
                    }
                }
                ItemStack mano = player.getInventory().getItemInMainHand();
                if (mano.hasItemMeta()) {
                    PersistentDataContainer pdc = mano.getItemMeta().getPersistentDataContainer();
                    String id = pdc.get(new NamespacedKey(plugin, "vehicle_id"), PersistentDataType.STRING);
                    if (id != null && plugin.getVehiculos().containsKey(id)) {
                        player.getInventory().setItemInMainHand(plugin.getVehiculos().get(id).crearItem(plugin, 100.0));
                        player.sendMessage(plugin.getMensaje("gasolina_recargada"));
                        return true;
                    }
                }
                player.sendMessage(plugin.color("&cSubete a un vehiculo o ten su llave en la mano para recargar gasolina."));
                return true;

            case "editar":
            case "edit":
                if (!sender.hasPermission("facuvehicles.admin")) {
                    sender.sendMessage(plugin.getMensaje("sin_permiso"));
                    return true;
                }
                if (args.length < 4) {
                    sender.sendMessage(plugin.color("&cUso: /vehiculo editar <id> <velocidad|cmd|vuela> <valor>"));
                    return true;
                }
                String vid = args[1].toLowerCase();
                if (!plugin.getVehiculos().containsKey(vid)) {
                    sender.sendMessage(plugin.color("&cEse vehiculo no existe."));
                    return true;
                }
                String campo = args[2].toLowerCase();
                String valor = args[3];
                if (campo.equals("velocidad")) {
                    plugin.getVehiclesConfig().set("vehiculos." + vid + ".velocidad", Double.parseDouble(valor));
                } else if (campo.equals("cmd")) {
                    plugin.getVehiclesConfig().set("vehiculos." + vid + ".custom_model_data", Integer.parseInt(valor));
                } else if (campo.equals("vuela")) {
                    plugin.getVehiclesConfig().set("vehiculos." + vid + ".vuela", Boolean.parseBoolean(valor));
                } else {
                    sender.sendMessage(plugin.color("&cCampo invalido. Usa: velocidad, cmd o vuela."));
                    return true;
                }
                plugin.guardarVehiclesConfig();
                plugin.cargarConfiguracion();
                sender.sendMessage(plugin.color("&aVehiculo &e" + vid + " &aactualizado y recargado."));
                return true;

            case "recargar":
            case "reload":
                if (!sender.hasPermission("facuvehicles.admin")) {
                    sender.sendMessage(plugin.getMensaje("sin_permiso"));
                    return true;
                }
                plugin.cargarConfiguracion();
                sender.sendMessage(plugin.getMensaje("recargado"));
                return true;

            default:
                enviarAyuda(sender);
                return true;
        }
    }

        public void abrirMenu(Player player, int pagina) {
        List<VehicleData> lista = new ArrayList<>(plugin.getVehiculos().values());
        int porPagina = 45;
        int totalPaginas = Math.max(1, (int) Math.ceil((double) lista.size() / porPagina));
        if (pagina >= totalPaginas) pagina = totalPaginas - 1;

        Inventory inv = Bukkit.createInventory(null, 54, plugin.color("&8Vehiculos (Pag. " + (pagina + 1) + "/" + totalPaginas + ")"));
        int inicio = pagina * porPagina;
        int fin = Math.min(inicio + porPagina, lista.size());

        for (int i = inicio; i < fin; i++) {
            inv.setItem(i - inicio, lista.get(i).crearItem(plugin, 100.0));
        }

        if (pagina > 0) {
            inv.setItem(45, crearBoton(Material.ARROW, "&ePagina Anterior", pagina));
        }
        if (pagina + 1 < totalPaginas) {
            inv.setItem(53, crearBoton(Material.ARROW, "&ePagina Siguiente", pagina + 2));
        }

        player.openInventory(inv);
    }

    private ItemStack crearBoton(Material mat, String nombre, int targetPage) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(plugin.color(nombre));
            meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "menu_page"), PersistentDataType.INTEGER, targetPage);
            item.setItemMeta(meta);
        }
        return item;
    }

    private void enviarAyuda(CommandSender sender) {
        sender.sendMessage(plugin.color("&8&m----------------------------------------"));
        sender.sendMessage(plugin.color(" &6&lFacuVehicles &7- Comandos disponibles:"));
        sender.sendMessage(plugin.color(" &e/vehiculo menu &8- &fAbre el catalogo de vehiculos"));
        sender.sendMessage(plugin.color(" &e/vehiculo dar <jugador> <id> &8- &fEntrega un vehiculo"));
        sender.sendMessage(plugin.color(" &e/vehiculo gasolina &8- &fLlena el tanque del vehiculo"));
        sender.sendMessage(plugin.color(" &e/vehiculo editar <id> <campo> <valor> &8- &fEdita stats"));
        sender.sendMessage(plugin.color(" &e/vehiculo recargar &8- &fRecarga vehicles.yml"));
        sender.sendMessage(plugin.color("&8&m----------------------------------------"));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("menu", "dar", "gasolina", "editar", "recargar");
        }
        String primero = List.of(args).get(0).toLowerCase();
        if (args.length == 2 && primero.equals("dar")) {
            return null;
        }
        if ((args.length == 3 && primero.equals("dar")) || (args.length == 2 && primero.equals("editar"))) {
            return new ArrayList<>(plugin.getVehiculos().keySet());
        }
        if (args.length == 3 && primero.equals("editar")) {
            return Arrays.asList("velocidad", "cmd", "vuela");
        }
        return new ArrayList<>();
    }
}
