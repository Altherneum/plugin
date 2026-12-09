package altherneum.fr.claim;

import com.destroystokyo.paper.event.block.TNTPrimeEvent;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Directional;
import org.bukkit.entity.AbstractVillager;
import org.bukkit.entity.Animals;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.ChestBoat;
import org.bukkit.entity.Enemy;
import org.bukkit.entity.EnderCrystal;
import org.bukkit.entity.Entity;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.Hanging;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.minecart.HopperMinecart;
import org.bukkit.entity.minecart.StorageMinecart;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Vehicle;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockBurnEvent;
import org.bukkit.event.block.BlockDispenseEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockFertilizeEvent;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.block.BlockIgniteEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.BlockSpreadEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityPlaceEvent;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.hanging.HangingPlaceEvent;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerHarvestBlockEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.entity.PlayerLeashEntityEvent;
import org.bukkit.event.player.PlayerUnleashEntityEvent;
import org.bukkit.event.player.PlayerShearEntityEvent;
import org.bukkit.event.player.PlayerTakeLecternBookEvent;
import org.bukkit.event.vehicle.VehicleDamageEvent;
import org.bukkit.event.vehicle.VehicleDestroyEvent;
import org.bukkit.event.vehicle.VehicleEnterEvent;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import java.io.IOException;
import java.util.List;

public class claimEvents implements Listener {
    @EventHandler
    public void onMove(PlayerMoveEvent e) throws IOException {
        Location from = e.getFrom();
        Location to = e.getTo();
        if (to == null) {
            return;
        }

        if (from.getWorld() != null && to.getWorld() != null
                && from.getWorld().equals(to.getWorld())
                && from.getChunk().getX() == to.getChunk().getX()
                && from.getChunk().getZ() == to.getChunk().getZ()) {
            return;
        }

        claimManager.handleClaimEntry(e.getPlayer(), to);
    }

    @EventHandler
    public void onTeleport(PlayerTeleportEvent e) throws IOException {
        claimManager.handleClaimEntry(e.getPlayer(), e.getTo());
    }

    @EventHandler
    public void onBreak(BlockBreakEvent e) throws IOException {
        deny(e.getPlayer(), e.getBlock(), claimAction.BREAK, e);
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent e) throws IOException {
        deny(e.getPlayer(), e.getBlock(), claimAction.PLACE, e);
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) throws IOException {
        Player player = e.getPlayer();
        if (e.getAction().equals(Action.PHYSICAL)) {
            Block block = e.getClickedBlock();
            if (block == null) {
                return;
            }
            Material type = block.getType();
            claimAction action = null;
            if (type.equals(Material.FARMLAND) || type.equals(Material.TURTLE_EGG)) {
                action = claimAction.BREAK;
            } else if (type.name().endsWith("_PRESSURE_PLATE") || type.equals(Material.TRIPWIRE)) {
                action = claimAction.INTERACT;
            }
            if (action != null) {
                deny(player, block, action, e);
            }
            return;
        }

        if (e.getAction().equals(Action.LEFT_CLICK_BLOCK)) {
            Block block = e.getClickedBlock();
            if (block != null && block.getType().equals(Material.FIRE)) {
                deny(player, block, claimAction.BREAK, e);
            }
            return;
        }

        if (!e.getAction().equals(Action.RIGHT_CLICK_BLOCK)) {
            return;
        }

        Block block = e.getClickedBlock();
        if (block == null) {
            return;
        }

        ItemStack item = e.getItem();
        Material type = block.getType();
        claimAction action = null;
        if (isContainer(block)) {
            action = claimAction.CONTAINER;
        } else if (isInteractable(type)) {
            action = claimAction.INTERACT;
        } else if (isVehicleItem(item)) {
            action = claimAction.PLACE_ITEM;
        } else {
            action = getToolAction(item, type);
            if (action == null && isFireStarter(item)) {
                action = claimAction.PLACE_ITEM;
            }
        }
        if (action != null) {
            deny(player, block, action, e);
        }
    }

    @EventHandler
    public void onInteractEntity(PlayerInteractEntityEvent e) throws IOException {
        claimAction action = entityAction(e.getRightClicked());
        if (!claimManager.canInteractAt(e.getPlayer(), e.getRightClicked().getLocation(), action)) {
            claimManager.sendProtectionMessage(e.getPlayer(), e.getRightClicked().getLocation());
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onArmorStandManipulate(PlayerArmorStandManipulateEvent e) throws IOException {
        if (!claimManager.canInteractAt(e.getPlayer(), e.getRightClicked().getLocation(), claimAction.ENTITY_INTERACT)) {
            claimManager.sendProtectionMessage(e.getPlayer(), e.getRightClicked().getLocation());
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onShear(PlayerShearEntityEvent e) throws IOException {
        if (!claimManager.canInteractAt(e.getPlayer(), e.getEntity().getLocation(), claimAction.ENTITY_INTERACT)) {
            claimManager.sendProtectionMessage(e.getPlayer(), e.getEntity().getLocation());
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onLeash(PlayerLeashEntityEvent e) throws IOException {
        if (!claimManager.canInteractAt(e.getPlayer(), e.getEntity().getLocation(), claimAction.ENTITY_INTERACT)) {
            claimManager.sendProtectionMessage(e.getPlayer(), e.getEntity().getLocation());
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onUnleash(PlayerUnleashEntityEvent e) throws IOException {
        if (!claimManager.canInteractAt(e.getPlayer(), e.getEntity().getLocation(), claimAction.ENTITY_INTERACT)) {
            claimManager.sendProtectionMessage(e.getPlayer(), e.getEntity().getLocation());
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent e) throws IOException {
        Player player = resolvePlayer(e.getDamager());
        if (player == null) {
            return;
        }

        claimAction action = damageAction(e.getEntity());
        if (action == null) {
            return;
        }

        if (!claimManager.canInteractAt(player, e.getEntity().getLocation(), action)) {
            claimManager.sendProtectionMessage(player, e.getEntity().getLocation());
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onBucketEmpty(PlayerBucketEmptyEvent e) throws IOException {
        Block block = e.getBlockClicked().getRelative(e.getBlockFace());
        if (!claimManager.canInteractAt(e.getPlayer(), block.getLocation(), claimAction.PLACE_ITEM)) {
            claimManager.sendProtectionMessage(e.getPlayer(), block.getLocation());
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onBucketFill(PlayerBucketFillEvent e) throws IOException {
        if (!claimManager.canInteractAt(e.getPlayer(), e.getBlockClicked().getLocation(), claimAction.INTERACT)) {
            claimManager.sendProtectionMessage(e.getPlayer(), e.getBlockClicked().getLocation());
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onHangingPlace(HangingPlaceEvent e) throws IOException {
        if (e.getPlayer() == null) {
            return;
        }
        if (!claimManager.canInteractAt(e.getPlayer(), e.getBlock().getLocation(), claimAction.PLACE_ITEM)) {
            claimManager.sendProtectionMessage(e.getPlayer(), e.getBlock().getLocation());
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onHangingBreak(HangingBreakByEntityEvent e) throws IOException {
        Player player = resolvePlayer(e.getRemover());
        if (player == null) {
            return;
        }
        if (!claimManager.canInteractAt(player, e.getEntity().getLocation(), claimAction.BREAK)) {
            claimManager.sendProtectionMessage(player, e.getEntity().getLocation());
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onEntityPlace(EntityPlaceEvent e) throws IOException {
        if (e.getPlayer() == null) {
            return;
        }
        if (!claimManager.canInteractAt(e.getPlayer(), e.getBlock().getLocation(), claimAction.PLACE_ITEM)) {
            claimManager.sendProtectionMessage(e.getPlayer(), e.getBlock().getLocation());
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onVehicleDamage(VehicleDamageEvent e) throws IOException {
        Player player = resolvePlayer(e.getAttacker());
        if (player == null) {
            return;
        }
        if (!claimManager.canInteractAt(player, e.getVehicle().getLocation(), claimAction.ENTITY_INTERACT)) {
            claimManager.sendProtectionMessage(player, e.getVehicle().getLocation());
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onVehicleDestroy(VehicleDestroyEvent e) throws IOException {
        Player player = resolvePlayer(e.getAttacker());
        if (player == null) {
            return;
        }
        if (!claimManager.canInteractAt(player, e.getVehicle().getLocation(), claimAction.ENTITY_INTERACT)) {
            claimManager.sendProtectionMessage(player, e.getVehicle().getLocation());
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onVehicleEnter(VehicleEnterEvent e) throws IOException {
        if (!(e.getEntered() instanceof Player player)) {
            return;
        }
        if (!claimManager.canInteractAt(player, e.getVehicle().getLocation(), claimAction.ENTITY_INTERACT)) {
            claimManager.sendProtectionMessage(player, e.getVehicle().getLocation());
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onExplode(EntityExplodeEvent e) {
        e.blockList().removeIf(block -> claimManager.isClaimed(block.getLocation()));
    }

    @EventHandler
    public void onExplosionDamage(EntityDamageEvent e) {
        if (e.getCause().equals(EntityDamageEvent.DamageCause.BLOCK_EXPLOSION)
                || e.getCause().equals(EntityDamageEvent.DamageCause.ENTITY_EXPLOSION)) {
            if (claimManager.isClaimed(e.getEntity().getLocation())) {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onBlockExplode(BlockExplodeEvent e) {
        e.blockList().removeIf(block -> claimManager.isClaimed(block.getLocation()));
    }

    @EventHandler
    public void onIgnite(BlockIgniteEvent e) {
        if (claimManager.isClaimed(e.getBlock().getLocation())) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onBurn(BlockBurnEvent e) {
        if (claimManager.isClaimed(e.getBlock().getLocation())) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onSpread(BlockSpreadEvent e) {
        if ((e.getSource().getType().equals(Material.FIRE) || e.getNewState().getType().equals(Material.FIRE))
                && claimManager.isClaimed(e.getBlock().getLocation())) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onFromTo(BlockFromToEvent e) {
        if (!e.getBlock().isLiquid()) {
            return;
        }
        claim source = claimManager.getClaimAt(e.getBlock().getLocation());
        claim destination = claimManager.getClaimAt(e.getToBlock().getLocation());
        if (destination != null && !sameClaim(source, destination)) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onPistonExtend(BlockPistonExtendEvent e) {
        if (!pistonAllowed(e.getBlock(), e.getBlocks(), e.getDirection())) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onPistonRetract(BlockPistonRetractEvent e) {
        if (!pistonAllowed(e.getBlock(), e.getBlocks(), e.getDirection().getOppositeFace())) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onEntityChangeBlock(EntityChangeBlockEvent e) {
        if (e.getEntity() instanceof FallingBlock) {
            return;
        }
        if (claimManager.isClaimed(e.getBlock().getLocation())) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onTntPrime(TNTPrimeEvent e) {
        if (claimManager.isClaimed(e.getBlock().getLocation())) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onDispense(BlockDispenseEvent e) {
        Material type = e.getItem().getType();
        if (!type.equals(Material.WATER_BUCKET) && !type.equals(Material.LAVA_BUCKET)
                && !type.equals(Material.POWDER_SNOW_BUCKET)) {
            return;
        }
        Block block = e.getBlock();
        if (!(block.getBlockData() instanceof Directional directional)) {
            return;
        }
        Block target = block.getRelative(directional.getFacing());
        if (claimManager.isClaimed(block.getLocation()) || claimManager.isClaimed(target.getLocation())) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onFertilize(BlockFertilizeEvent e) throws IOException {
        if (e.getPlayer() == null) {
            return;
        }
        if (!claimManager.canInteractAt(e.getPlayer(), e.getBlock().getLocation(), claimAction.INTERACT)) {
            claimManager.sendProtectionMessage(e.getPlayer(), e.getBlock().getLocation());
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onHarvest(PlayerHarvestBlockEvent e) throws IOException {
        if (!claimManager.canInteractAt(e.getPlayer(), e.getHarvestedBlock().getLocation(), claimAction.INTERACT)) {
            claimManager.sendProtectionMessage(e.getPlayer(), e.getHarvestedBlock().getLocation());
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onLectern(PlayerTakeLecternBookEvent e) throws IOException {
        if (!claimManager.canInteractAt(e.getPlayer(), e.getLectern().getLocation(), claimAction.CONTAINER)) {
            claimManager.sendProtectionMessage(e.getPlayer(), e.getLectern().getLocation());
            e.setCancelled(true);
        }
    }

    private void deny(Player player, Block block, claimAction action, org.bukkit.event.Cancellable event)
            throws IOException {
        if (!claimManager.canInteractAt(player, block.getLocation(), action)) {
            claimManager.sendProtectionMessage(player, block.getLocation());
            event.setCancelled(true);
        }
    }

    private Player resolvePlayer(Entity entity) {
        if (entity instanceof Player player) {
            return player;
        }
        if (entity instanceof Projectile projectile && projectile.getShooter() instanceof Player player) {
            return player;
        }
        return null;
    }

    private claimAction damageAction(Entity entity) {
        if (entity instanceof Player) {
            return claimAction.PVP;
        }
        if (entity instanceof AbstractVillager || entity instanceof ArmorStand) {
            return claimAction.ENTITY_INTERACT;
        }
        if (entity instanceof Enemy) {
            return claimAction.KILL_HOSTILE;
        }
        if (entity instanceof Animals) {
            return claimAction.KILL_PASSIVE;
        }
        if (entity instanceof Hanging) {
            return claimAction.BREAK;
        }
        if (entity instanceof Vehicle) {
            return claimAction.ENTITY_INTERACT;
        }
        if (entity instanceof EnderCrystal) {
            return claimAction.BREAK;
        }
        if (entity instanceof LivingEntity) {
            return claimAction.KILL_PASSIVE;
        }
        return null;
    }

    private claimAction entityAction(Entity entity) {
        if (entity instanceof StorageMinecart || entity instanceof HopperMinecart
                || entity instanceof ChestBoat) {
            return claimAction.CONTAINER;
        }
        return claimAction.ENTITY_INTERACT;
    }

    private boolean isContainer(Block block) {
        Material type = block.getType();
        if (type.equals(Material.ENDER_CHEST) || type.equals(Material.BEACON)
                || type.equals(Material.VAULT)) {
            return true;
        }
        return block.getState() instanceof InventoryHolder;
    }

    private boolean isInteractable(Material type) {
        String name = type.name();
        if (name.endsWith("_DOOR") || name.endsWith("_TRAPDOOR") || name.endsWith("_FENCE_GATE")
                || name.endsWith("_BUTTON") || name.endsWith("_BED") || name.endsWith("_SIGN")
                || name.endsWith("_CANDLE") || name.endsWith("_CAKE") || name.endsWith("_CAULDRON")
                || name.endsWith("_ANVIL") || name.endsWith("_COPPER_BULB")) {
            return true;
        }
        switch (type) {
            case LEVER:
            case BELL:
            case NOTE_BLOCK:
            case JUKEBOX:
            case COMPOSTER:
            case FLOWER_POT:
            case CAMPFIRE:
            case SOUL_CAMPFIRE:
            case RESPAWN_ANCHOR:
            case DAYLIGHT_DETECTOR:
            case COMPARATOR:
            case REPEATER:
            case TARGET:
            case LIGHTNING_ROD:
            case DRAGON_EGG:
            case TURTLE_EGG:
            case SNIFFER_EGG:
            case FROGSPAWN:
            case BEE_NEST:
            case BEEHIVE:
            case SWEET_BERRY_BUSH:
            case CAVE_VINES:
            case CAVE_VINES_PLANT:
            case TWISTING_VINES:
            case WEEPING_VINES:
            case SCULK_SENSOR:
            case CALIBRATED_SCULK_SENSOR:
            case TRIAL_SPAWNER:
            case CREAKING_HEART:
            case LODESTONE:
            case REDSTONE_ORE:
            case DEEPSLATE_REDSTONE_ORE:
            case CRAFTING_TABLE:
            case ENCHANTING_TABLE:
            case GRINDSTONE:
            case LOOM:
            case CARTOGRAPHY_TABLE:
            case SMITHING_TABLE:
            case STONECUTTER:
            case FLETCHING_TABLE:
            case CAKE:
            case CANDLE:
            case CAULDRON:
            case COPPER_BULB:
            case ANVIL:
            case SPAWNER:
            case END_PORTAL_FRAME:
                return true;
            default:
                return false;
        }
    }

    private claimAction getToolAction(ItemStack item, Material blockType) {
        if (item == null) {
            return null;
        }
        Material itemType = item.getType();
        String itemName = itemType.name();
        String blockName = blockType.name();
        if (itemName.endsWith("_SPAWN_EGG")) {
            return claimAction.ENTITY_INTERACT;
        }
        if (itemName.endsWith("_SHOVEL")) {
            if (blockType.equals(Material.GRASS_BLOCK) || blockType.equals(Material.DIRT)
                    || blockType.equals(Material.PODZOL) || blockType.equals(Material.MYCELIUM)
                    || blockType.equals(Material.COARSE_DIRT) || blockType.equals(Material.ROOTED_DIRT)) {
                return claimAction.INTERACT;
            }
            if (blockType.equals(Material.SNOW) || blockType.equals(Material.SNOW_BLOCK)) {
                return claimAction.BREAK;
            }
        }
        if (itemName.endsWith("_HOE")) {
            if (blockType.equals(Material.GRASS_BLOCK) || blockType.equals(Material.DIRT)
                    || blockType.equals(Material.COARSE_DIRT) || blockType.equals(Material.ROOTED_DIRT)) {
                return claimAction.INTERACT;
            }
        }
        if (itemName.endsWith("_AXE")) {
            if (blockName.endsWith("_LOG") || blockName.endsWith("_WOOD") || blockName.endsWith("_STEM")
                    || blockName.endsWith("_HYPHAE") || blockName.contains("COPPER")) {
                return claimAction.INTERACT;
            }
        }
        if (itemType.equals(Material.HONEYCOMB) && blockName.contains("COPPER")) {
            return claimAction.INTERACT;
        }
        if (itemType.equals(Material.BONE_MEAL)) {
            return claimAction.INTERACT;
        }
        if (itemName.endsWith("_DYE") || itemType.equals(Material.INK_SAC)
                || itemType.equals(Material.GLOW_INK_SAC)) {
            if (blockName.endsWith("_SIGN")) {
                return claimAction.INTERACT;
            }
        }
        if (itemType.equals(Material.SHEARS)) {
            if (blockType.equals(Material.PUMPKIN) || blockType.equals(Material.BEE_NEST)
                    || blockType.equals(Material.BEEHIVE)) {
                return claimAction.INTERACT;
            }
        }
        if (itemType.equals(Material.GLASS_BOTTLE) && blockType.equals(Material.WATER)) {
            return claimAction.INTERACT;
        }
        if (itemType.equals(Material.LEAD) && blockName.endsWith("_FENCE")) {
            return claimAction.ENTITY_INTERACT;
        }
        return null;
    }

    private boolean isVehicleItem(ItemStack item) {
        if (item == null) {
            return false;
        }
        String name = item.getType().name();
        return name.endsWith("_BOAT") || name.endsWith("_RAFT") || name.endsWith("MINECART");
    }

    private boolean isFireStarter(ItemStack item) {
        return item != null && (item.getType().equals(Material.FLINT_AND_STEEL)
                || item.getType().equals(Material.FIRE_CHARGE));
    }

    private boolean pistonAllowed(Block piston, List<Block> blocks, BlockFace direction) {
        claim pistonClaim = claimManager.getClaimAt(piston.getLocation());
        for (Block block : blocks) {
            claim blockClaim = claimManager.getClaimAt(block.getLocation());
            claim destinationClaim = claimManager.getClaimAt(block.getRelative(direction).getLocation());
            if (!sameClaim(pistonClaim, blockClaim) || !sameClaim(pistonClaim, destinationClaim)) {
                return false;
            }
        }
        return true;
    }

    private boolean sameClaim(claim first, claim second) {
        if (first == null && second == null) {
            return true;
        }
        if (first == null || second == null) {
            return false;
        }
        return first.getKey().equals(second.getKey());
    }
}
