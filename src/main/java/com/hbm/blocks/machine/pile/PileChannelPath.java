package com.hbm.blocks.machine.pile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import java.util.Optional;

/** Полный прямой проход через объём: с одной внешней грани до другой. */
public record PileChannelPath(BlockPos entry, Direction direction, int length, PileChannelType type) {
    public PileChannelPath {
        entry = entry.immutable();
        if (length < 5 || length > 16) throw new IllegalArgumentException("Недопустимая длина канала");
    }

    public BlockPos at(int index) {
        if (index < 0 || index >= length) throw new IndexOutOfBoundsException(index);
        return entry.relative(direction, index);
    }

    public BlockPos exit() {
        return at(length - 1);
    }

    public PilePart partAt(int index) {
        // Управляющий канал остаётся сквозным внутри, но снизу закрыт.
        if (type == PileChannelType.CONTROL) {
            if (index == 0) return direction == Direction.DOWN ? PilePart.CONTROL : PilePart.CONTROL_END;
            if (index == length - 1) return direction == Direction.DOWN ? PilePart.CONTROL_END : PilePart.CONTROL;
        }
        if (index == 0) return type.entryPart();
        if (index == length - 1) return type.exitPart();
        return PilePart.CHANNEL;
    }

    public static Optional<PileChannelPath> of(PileBounds bounds, BlockPos entry, Direction direction) {
        PileChannelType type = PileChannelType.forDirection(bounds.inward(), direction);
        int length = switch (type) {
            case FUEL -> bounds.depth();
            case VENTILATION -> bounds.width();
            case CONTROL -> bounds.height();
        };
        if (bounds.contains(entry.relative(direction.getOpposite()))
                || bounds.contains(entry.relative(direction, length))) return Optional.empty();
        PileChannelPath path = new PileChannelPath(entry, direction, length, type);
        for (int i = 0; i < length; i++) {
            BlockPos pos = path.at(i);
            if (!bounds.contains(pos) || bounds.isEdge(pos) || bounds.origin().equals(pos))
                return Optional.empty();
        }
        return Optional.of(path);
    }
}
