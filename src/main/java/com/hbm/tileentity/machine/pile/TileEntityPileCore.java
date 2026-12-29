package com.hbm.tileentity.machine.pile;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.CTBlocks;
import com.hbm.blocks.machine.pile.BlockPile;
import com.hbm.blocks.machine.pile.PileBounds;
import com.hbm.blocks.machine.pile.PileChannelPath;
import com.hbm.blocks.machine.pile.PileChannelType;
import com.hbm.blocks.machine.pile.PileLayout;
import com.hbm.blocks.machine.pile.PilePart;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.network.PacketDispatcher;
import com.hbm.network.client.AuxParticlePacketNT;
import com.hbm.network.client.BufPacket;
import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.items.weapon.sedna.factory.BulletConfigRegistry;
import io.netty.buffer.ByteBuf;
import com.hbm.items.machine.ItemPileRodMK2;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.ListTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Контроллер геометрии и жизненного цикла новой поленницы. */
public class TileEntityPileCore extends TileEntityPileBaseMK2 implements IBufPacketReceiver {
    public static final int MAX_HEAT = 800;
    private PileBounds bounds;
    private double highestHeat;
    private boolean wasFullyLoaded;
    private UUID structureId;
    private List<PileLayout.Cell> cells = List.of();
    private boolean disassembling;
    private final List<PileChannel> channels = new ArrayList<>();
    private PileSimulation simulation;
    private final Map<BlockPos, PilePart> channelParts = new HashMap<>();

    public TileEntityPileCore(BlockPos pos, BlockState state) {
        super(ModTileEntity.PILE_MK2_CORE.get(), pos, state);
    }

    public void initialize(PileBounds layout, UUID id) {
        bounds = layout;
        structureId = id;
        cells = PileLayout.initial(layout);
        highestHeat = 0;
        wasFullyLoaded = false;
        channels.clear();
        channelParts.clear();
        simulation = null;
        bind(worldPosition, id);
    }

    public PileBounds getBounds() {
        return bounds;
    }

    public List<PileChannel> getChannels(PileChannelType type) {
        return channels.stream().filter(channel -> channel.path().type() == type).toList();
    }

    /** Номер в списке каналов одного типа, как в исходной реализации. */
    public int getChannelNumber(PileChannel target) {
        int index = 0;
        for (PileChannel channel : channels) {
            if (channel == target) return index;
            if (channel.path().type() == target.path().type()) index++;
        }
        return -1;
    }

    public PileChannel getChannel(PileChannelType type, BlockPos entry) {
        for (PileChannel channel : channels)
            if (channel.path().type() == type && channel.path().entry().equals(entry)) return channel;
        return null;
    }

    public boolean insertRod(PileChannel channel, ItemStack rod) {
        if (level == null || level.isClientSide || disassembling || !channels.contains(channel)
                || channel.path().type() != PileChannelType.FUEL || rod.getCount() != 1
                || !(rod.getItem() instanceof ItemPileRodMK2)) return false;
        BlockPos outlet = channel.path().exit().relative(channel.path().direction());
        if (!level.isInWorldBounds(outlet) || !level.hasChunkAt(outlet)) return false;
        for (int i = 0; i < channel.path().length(); i++) {
            BlockPos pos = channel.path().at(i);
            if (!owns(pos) || level.getBlockState(pos).getValue(BlockPile.PART) != channel.path().partAt(i))
                return false;
        }
        dropRod(channel, channel.pushRod(rod));
        setChanged();
        return true;
    }

    private void dropRod(PileChannel channel, ItemStack rod) {
        if (rod.isEmpty()) return;
        BlockPos outlet = channel.path().exit().relative(channel.path().direction());
        // При разборке контроллера сохраняем стержни даже при выгруженном выходе.
        if (!level.hasChunkAt(outlet) || !level.isInWorldBounds(outlet)) outlet = worldPosition;
        // Выход расположен над центром ленты. Vanilla popResource добавляет
        // случайную позицию и скорость, из-за чего предметы пролетают мимо.
        ItemEntity entity = new ItemEntity(level, outlet.getX() + 0.5,
                outlet.getY() + 0.5, outlet.getZ() + 0.5, rod.copy());
        entity.setDeltaMovement(Vec3.ZERO);
        entity.setDefaultPickUpDelay();
        level.addFreshEntity(entity);
    }

    private void ejectRods(PileChannel channel) {
        for (ItemStack rod : channel.drainRods()) dropRod(channel, rod);
    }

    public boolean drillChannel(BlockPos entry, Direction direction) {
        if (level == null || level.isClientSide || bounds == null || disassembling) return false;
        PileChannelPath path = PileChannelPath.of(bounds, entry, direction).orElse(null);
        if (path == null) return false;
        PileChannel old = getChannel(path.type(), entry);
        boolean removing = old != null && old.path().equals(path);
        // Управляющий канал сверлится только сверху. Старый нижний канал можно удалить.
        if (path.type() == PileChannelType.CONTROL && direction != Direction.DOWN && !removing)
            return false;

        // Ничего не меняем до проверки принадлежности и состояния всех ячеек.
        for (int i = 0; i < path.length(); i++) {
            BlockPos pos = path.at(i);
            PilePart expected = removing ? path.partAt(i) : PilePart.DUMMY;
            if (!owns(pos)) return false;
            PilePart actual = level.getBlockState(pos).getValue(BlockPile.PART);
            if (actual != expected && !(removing && expected == PilePart.CONTROL_END && actual == PilePart.CONTROL)) return false;
            if (!removing && channelParts.containsKey(pos)) return false;
        }

        if (!applyChannel(path, removing)) return false;
        if (removing) {
            ejectRods(old);
            channels.remove(old);
            simulation = null;
            for (int i = 0; i < path.length(); i++) channelParts.remove(path.at(i));
        } else {
            addChannel(new PileChannel(path));
        }
        setChanged();
        level.playSound(null, entry.getX() + 0.5, entry.getY() + 0.5, entry.getZ() + 0.5,
                SoundEvents.ITEM_BREAK, SoundSource.BLOCKS,
                1.0F, removing ? 0.75F : 1.25F);
        return true;
    }

    private boolean applyChannel(PileChannelPath path, boolean removing) {
        int changed = 0;
        for (; changed < path.length(); changed++) {
            BlockPos pos = path.at(changed);
            PilePart target = removing ? PilePart.DUMMY : path.partAt(changed);
            if (!level.setBlock(pos, level.getBlockState(pos).setValue(BlockPile.PART, target),
                    Block.UPDATE_CLIENTS)) break;
            // Смена PART не заменяет блок, поэтому уведомление CT требуется явно.
            CTBlocks.notifyArea(level, pos);
        }
        if (changed == path.length()) return true;
        // Не оставляем частично просверленный проход, если одна из замен отклонена.
        for (int i = changed - 1; i >= 0; i--) {
            BlockPos pos = path.at(i);
            if (owns(pos)) {
                level.setBlock(pos, level.getBlockState(pos).setValue(BlockPile.PART,
                        removing ? path.partAt(i) : PilePart.DUMMY), Block.UPDATE_CLIENTS);
                CTBlocks.notifyArea(level, pos);
            }
        }
        return false;
    }

    private boolean addChannel(PileChannel channel) {
        PileChannelPath path = channel.path();
        for (int i = 0; i < path.length(); i++)
            if (channelParts.containsKey(path.at(i))) return false;
        channels.add(channel);
        simulation = null;
        for (int i = 0; i < path.length(); i++) channelParts.put(path.at(i), path.partAt(i));
        return true;
    }

    public boolean owns(BlockPos pos) {
        return level != null && structureId != null && level.hasChunkAt(pos)
                && level.getBlockState(pos).is(ModBlocks.PILE.get())
                && level.getBlockEntity(pos) instanceof TileEntityPileBaseMK2 part
                && part.belongsTo(worldPosition, structureId);
    }

    // Разбираем только принадлежащие этому поколению сборки блоки.
    // Разрушенный игроком блок не восстанавливаем; выгруженные элементы очистятся при загрузке.
    public void disassemble(BlockPos removed) {
        if (level == null || level.isClientSide || disassembling) return;
        disassembling = true;
        try {
            for (PileChannel channel : channels) ejectRods(channel);
            setChanged();
            BlockState brick = ModBlocks.PILE_BRICK.get().defaultBlockState();
            for (PileLayout.Cell cell : cells) {
                BlockPos pos = cell.pos();
                if (!pos.equals(worldPosition) && !pos.equals(removed) && owns(pos))
                    level.setBlock(pos, brick, Block.UPDATE_ALL);
            }
            if (!worldPosition.equals(removed) && owns(worldPosition))
                level.setBlock(worldPosition, brick, Block.UPDATE_ALL);
        } finally {
            disassembling = false;
        }
    }

    @Override
    public void removedFromStructure() {
        disassemble(worldPosition);
    }

    public double getHighestHeat() { return highestHeat; }

    private boolean fullyLoaded() {
        BlockPos a = bounds.at(-bounds.down(), -bounds.left(), 0);
        BlockPos b = bounds.at(bounds.up(), bounds.right(), bounds.depth() - 1);
        int minX = Math.min(a.getX(), b.getX()) >> 4;
        int maxX = Math.max(a.getX(), b.getX()) >> 4;
        int minZ = Math.min(a.getZ(), b.getZ()) >> 4;
        int maxZ = Math.max(a.getZ(), b.getZ()) >> 4;
        for (int x = minX; x <= maxX; x++)
            for (int z = minZ; z <= maxZ; z++)
                if (!level.hasChunkAt(new BlockPos(x << 4, worldPosition.getY(), z << 4))) return false;
        return true;
    }

    private boolean validateLoadedCells() {
        for (PileLayout.Cell cell : cells) {
            BlockPos member = cell.pos();
            if (!level.hasChunkAt(member)) continue;
            if (!owns(member)) return false;
            BlockState state = level.getBlockState(member);
            PilePart expected = channelParts.getOrDefault(member, cell.part());
            PilePart actual = state.getValue(BlockPile.PART);
            // Миграция ранее сформированных каналов: нижний торец раньше был CONTROL.
            if (expected == PilePart.CONTROL_END && actual == PilePart.CONTROL) {
                if (!level.setBlock(member, state.setValue(BlockPile.PART, expected), Block.UPDATE_CLIENTS))
                    return false;
                CTBlocks.notifyArea(level, member);
            } else if (actual != expected) return false;
        }
        return true;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TileEntityPileCore core) {
        if (level.isClientSide || core.disassembling) return;
        if (core.bounds == null || core.structureId == null || !core.owns(pos)) {
            core.disassemble(null);
            if (level.getBlockEntity(pos) == core)
                level.setBlock(pos, ModBlocks.PILE_BRICK.get().defaultBlockState(), Block.UPDATE_ALL);
            return;
        }

        boolean loaded = core.fullyLoaded();
        // После загрузки последнего чанка проверяем весь объём до возобновления реакции.
        if ((loaded && !core.wasFullyLoaded || Math.floorMod(level.getGameTime() + pos.asLong(), 40) == 0)
                && !core.validateLoadedCells()) {
            core.disassemble(null);
            return;
        }
        core.wasFullyLoaded = loaded;
        if (!loaded) return;

        if (core.simulation == null) core.simulation = new PileSimulation(core.bounds, core.channels);
        core.highestHeat = core.simulation.tick(core::ventParticles);
        if (!core.channels.isEmpty()) core.setChanged();
        if (core.highestHeat > MAX_HEAT) {
            core.meltdown();
            return;
        }
        if (level.getGameTime() % 5 == 0)
            PacketDispatcher.sendToAllAround(new BufPacket(pos, core), level, pos, 25);
    }

    private void ventParticles(PileChannel channel, double capacity) {
        if (level.getGameTime() % 3 != 0) return;
        BlockPos exit = channel.path().exit();
        Direction dir = channel.path().direction();
        double x = exit.getX() + 0.5 + dir.getStepX() * 0.625;
        double y = exit.getY() + 0.5;
        double z = exit.getZ() + 0.5 + dir.getStepZ() * 0.625;
        CompoundTag data = new CompoundTag();
        data.putString("type", "tower");
        data.putFloat("lift", 1F);
        data.putFloat("base", (0.125F + level.random.nextFloat() * 0.125F) * (float) capacity);
        data.putFloat("max", (float) capacity);
        data.putFloat("strafe", 0.0025F);
        data.putBoolean("noWind", true);
        data.putInt("life", 20 + level.random.nextInt(30));
        data.putInt("color", 0xa0a0a0);
        PacketDispatcher.sendToAllAround(new AuxParticlePacketNT(data, x, y, z), level, worldPosition, 150);
    }

    private void meltdown() {
        List<PileChannel> fuel = getChannels(PileChannelType.FUEL);
        if (fuel.isEmpty()) return;
        double x = 0, z = 0;
        for (PileChannel channel : fuel) {
            BlockPos a = channel.path().entry(), b = channel.path().exit();
            x += (a.getX() + b.getX()) / 2.0 + 0.5;
            z += (a.getZ() + b.getZ()) / 2.0 + 0.5;
        }
        x /= fuel.size();
        z /= fuel.size();
        double y = worldPosition.getY() + bounds.up();

        // Начало аварии удаляет контроллер; повторное срабатывание исключено.
        // Как в оригинале: сначала разборка, затем игровой взрыв и горящие обломки.
        Level world = level;
        disassemble(null);
        world.explode(null, x, y, z, 15F, true, Level.ExplosionInteraction.BLOCK);
        for (int i = 0; i < 15; i++) {
            double upward = 1 + world.random.nextDouble() * 0.5;
            EntityBulletBaseMK4 fragment = new EntityBulletBaseMK4(world, null,
                    BulletConfigRegistry.PILE_DEBRIS, 100F, 0.35F,
                    x, y + 1, z, 0, upward, 0);
            world.addFreshEntity(fragment);
        }
    }

    @Override public void serialize(ByteBuf buf) { buf.writeDouble(highestHeat); }
    @Override public void deserialize(ByteBuf buf) {
        double heat = buf.readDouble();
        highestHeat = Double.isFinite(heat) ? Math.max(0, heat) : 0;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (bounds == null || structureId == null) return;
        CompoundTag geometry = new CompoundTag();
        geometry.putString("Inward", bounds.inward().getName());
        geometry.putInt("Up", bounds.up());
        geometry.putInt("Down", bounds.down());
        geometry.putInt("Left", bounds.left());
        geometry.putInt("Right", bounds.right());
        geometry.putInt("Depth", bounds.depth());
        tag.put("Geometry", geometry);
        tag.putUUID("StructureId", structureId);
        tag.putDouble("HighestHeat", highestHeat);
        ListTag channelTags = new ListTag();
        for (PileChannel channel : channels) channelTags.add(channel.save());
        tag.put("Channels", channelTags);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        bounds = null;
        structureId = null;
        wasFullyLoaded = false;
        highestHeat = 0;
        cells = List.of();
        disassembling = false;
        channels.clear();
        channelParts.clear();
        simulation = null;
        if (!tag.contains("Geometry", Tag.TAG_COMPOUND) || !tag.hasUUID("StructureId")) return;
        CompoundTag geometry = tag.getCompound("Geometry");
        Direction inward = Direction.byName(geometry.getString("Inward"));
        if (inward == null) return;
        try {
            PileBounds loaded = new PileBounds(worldPosition, inward, geometry.getInt("Up"),
                    geometry.getInt("Down"), geometry.getInt("Left"), geometry.getInt("Right"),
                    geometry.getInt("Depth"));
            UUID id = tag.getUUID("StructureId");
            if (!belongsTo(worldPosition, id)) return;
            bounds = loaded;
            structureId = id;
            double savedHeat = tag.getDouble("HighestHeat");
            highestHeat = Double.isFinite(savedHeat) ? Math.max(0, savedHeat) : 0;
            cells = PileLayout.initial(loaded);
            ListTag channelTags = tag.getList("Channels", Tag.TAG_COMPOUND);
            // Пересекающиеся или выходящие за объём записи отклоняем.
            for (int i = 0; i < channelTags.size() && i < cells.size(); i++)
                PileChannel.load(loaded, channelTags.getCompound(i)).ifPresent(this::addChannel);
        } catch (IllegalArgumentException ignored) {
            // Повреждённые данные не должны создавать произвольный объём обхода.
        }
    }
}
