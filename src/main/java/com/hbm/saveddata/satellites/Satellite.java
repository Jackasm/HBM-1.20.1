package com.hbm.saveddata.satellites;

import com.hbm.items.ModItems;
import com.hbm.saveddata.SatelliteSavedData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public abstract class Satellite {

    public static final List<Class<? extends Satellite>> satellites = new ArrayList<>();
    public static final HashMap<Item, Class<? extends Satellite>> itemToClass = new HashMap<>();

    public enum InterfaceActions {
        HAS_MAP,        //lets the interface display loaded chunks
        CAN_CLICK,      //enables onClick events
        SHOW_COORDS,    //enables coordinates as a mouse tooltip
        HAS_RADAR,      //lets the interface display loaded entities
        HAS_ORES        //like HAS_MAP but only shows ores
    }

    public enum CoordActions {
        HAS_Y           //enables the Y-coord field which is disabled by default
    }

    public enum Interfaces {
        NONE,           //does not interact with any sat interface (i.e. asteroid miners)
        SAT_PANEL,      //allows to interact with the sat interface panel (for graphical applications)
        SAT_COORD       //allows to interact with the sat coord remote (for teleportation or other coord related actions)
    }

    public List<InterfaceActions> ifaceAcs = new ArrayList<>();
    public List<CoordActions> coordAcs = new ArrayList<>();
    public Interfaces satIface = Interfaces.NONE;

    public static void register() {
        registerSatellite(SatelliteMapper.class, ModItems.SAT_MAPPER.get());
        registerSatellite(SatelliteScanner.class, ModItems.SAT_SCANNER.get());
        registerSatellite(SatelliteRadar.class, ModItems.SAT_RADAR.get());
        registerSatellite(SatelliteLaser.class, ModItems.SAT_LASER.get());
        registerSatellite(SatelliteResonator.class, ModItems.SAT_RESONATOR.get());
        registerSatellite(SatelliteRelay.class, ModItems.SAT_FOEQ.get());
        registerSatellite(SatelliteMiner.class, ModItems.SAT_MINER.get());
        registerSatellite(SatelliteLunarMiner.class, ModItems.SAT_LUNAR_MINER.get());
        registerSatellite(SatelliteHorizons.class, ModItems.SAT_GERALD.get());
        registerSatellite(SatelliteScience.class, ModItems.SAT_SCIENCE.get());
        registerSatellite(SatelliteDetector.class, ModItems.SAT_DETECTOR.get());
        registerSatellite(SatelliteRayScan.class, ModItems.SAT_RAY_SCAN.get());
        registerSatellite(SatellitePrecisionLaser.class, ModItems.SAT_PRECISION_LASER.get());
        registerSatellite(SatelliteASAT.class, ModItems.SAT_ASAT.get());
        registerSatellite(SatelliteDeathRay.class, ModItems.SAT_DEATH_RAY.get());
    }

    public static void registerSatellite(Class<? extends Satellite> sat, Item item) {
        if (!itemToClass.containsKey(item) && !itemToClass.containsValue(sat)) {
            satellites.add(sat);
            itemToClass.put(item, sat);
        }
    }

    public static void orbit(Level level, int id, int freq, double x, double y, double z) {
        if (level instanceof ServerLevel serverLevel) {
            insertSatellite(serverLevel, id, freq, x, y, z);
        }
    }

    /** Завершает доставку одного орбитального груза. */
    public static boolean deliverPayload(ServerLevel level, ItemStack payload, int freq, double x, double y, double z) {
        if (payload.getCount() != 1) return false;
        SatelliteSavedData data = SatelliteSavedData.getData(level);
        Satellite existing = data.getSatFromFreq(freq);
        if (existing == null) {
            return insertSatellite(level, getIDFromItem(payload.getItem()), freq, x, y, z);
        }
        if (!existing.acceptPayload(level, payload)) return false;
        data.setDirty();
        return true;
    }

    private static boolean insertSatellite(ServerLevel level, int id, int freq, double x, double y, double z) {
        if (id < 0 || id >= satellites.size()) return false;
        SatelliteSavedData data = SatelliteSavedData.getData(level);
        if (data.isFreqTaken(freq)) return false;
        Satellite satellite = create(id);
        if (satellite == null) return false;
        data.sats.put(freq, satellite);
        satellite.onOrbit(level, x, y, z);
        data.setDirty();
        return true;
    }

    protected boolean acceptPayload(ServerLevel level, ItemStack payload) {
        return false;
    }

    public static Satellite create(int id) {
        Satellite sat = null;

        try {
            Class<? extends Satellite> c = satellites.get(id);
            sat = c.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return sat;
    }

    public static int getIDFromItem(Item item) {
        Class<? extends Satellite> sat = itemToClass.get(item);
        return satellites.indexOf(sat);
    }

    public int getID() {
        return satellites.indexOf(this.getClass());
    }

    public int targetX, targetZ, posX, posY, posZ;
    public String tx = "";

    public String getType() {
        return getClass().getSimpleName();
    }

    public net.minecraft.network.chat.Component[] getInfo(Level level) {
        return itemToClass.entrySet().stream().filter(e -> e.getValue() == getClass())
                .map(e -> net.minecraft.network.chat.Component.translatable(e.getKey().getDescriptionId()))
                .toArray(net.minecraft.network.chat.Component[]::new);
    }

    public void onCommand(Level level, String... cmd) {
        if (cmd.length == 0) return;
        switch (cmd[0]) {
            case "settarget" -> {
                if (cmd.length == 3 || cmd.length == 4) {
                    int x = com.hbm.api.redstoneoverradio.IRORInteractive.parseInt(cmd[1],Integer.MIN_VALUE,Integer.MAX_VALUE);
                    int z = com.hbm.api.redstoneoverradio.IRORInteractive.parseInt(cmd[cmd.length - 1],Integer.MIN_VALUE,Integer.MAX_VALUE);
                    targetX = x; targetZ = z;
                }
            }
            case "gettarget" -> tx = targetX + ";" + targetZ;
            case "gettargetx" -> tx = Integer.toString(targetX);
            case "gettargetz" -> tx = Integer.toString(targetZ);
            case "getpositiondata" -> tx = getPositionData();
        }
        onCommandImpl(level, cmd);
    }

    public String getPositionData() {
        return posX + "-" + posY + "-" + posZ;
    }

    public void onCommandImpl(Level level, String... cmd) {}

    public void writeToNBT(CompoundTag nbt) {
        nbt.putInt("targetX", targetX); nbt.putInt("targetZ", targetZ);
        nbt.putInt("posX", posX); nbt.putInt("posY", posY); nbt.putInt("posZ", posZ);
        nbt.putString("tx", tx);
    }

    public void readFromNBT(CompoundTag nbt) {
        targetX=nbt.getInt("targetX"); targetZ=nbt.getInt("targetZ"); tx=nbt.getString("tx");
        if(nbt.contains("posX")){
            posX=nbt.getInt("posX");posY=nbt.getInt("posY");posZ=nbt.getInt("posZ");
        }else generatePosition();
    }
    private void generatePosition(){
        var random=java.util.concurrent.ThreadLocalRandom.current();
        posX=random.nextInt(100000);posY=random.nextInt(100000);posZ=random.nextInt(100000);
    }

    public void onOrbit(Level level, double x, double y, double z) {
        targetX=(int)Math.floor(x);targetZ=(int)Math.floor(z);
        generatePosition();
        com.hbm.tileentity.network.RTTYSystem.broadcast(level,"SAT_LINK","Established connection to "+getType()+" at "+targetX+" / "+targetZ);
    }

    public void onClick(Level level, int x, int z) { }

    public void onCoordAction(Level level, Player player, int x, int y, int z) { }
}