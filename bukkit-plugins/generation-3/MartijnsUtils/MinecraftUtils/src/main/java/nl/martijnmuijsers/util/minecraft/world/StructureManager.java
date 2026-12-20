package nl.martijnmuijsers.util.minecraft.world;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.generator.structure.Structure;
import java.util.Optional;

public interface StructureManager {

    static StructureManager instance() {
        return Stub.INSTANCE;
    }

    static Structure getBukkitStructureByName(String name) {
        throw new UnsupportedOperationException();
    }

    Optional<MartijnsStructurePiece> getClosestStructurePieceDefault(ChunkCoordinatesForStructures.ChunkCoordinatesSearchCenter center, double maxSearchDistance, Optional<Structure> optionalStructureType);

    boolean isInsideStructurePiece(ChunkCoordinatesForStructures.ChunkCoordinatesSearchCenter center, Optional<Structure> optionalStructureType);

    boolean isInsideStructurePiece(ChunkCoordinatesForStructures.ChunkCoordinatesSearchCenter center, Optional<Structure> optionalStructureType, String structurePieceName);

    boolean isInsideStructurePieceWithStructureTemplateName(ChunkCoordinatesForStructures.ChunkCoordinatesSearchCenter center, Optional<Structure> optionalStructureType, String structureTemplateName);

    boolean isNearStructurePiece(ChunkCoordinatesForStructures.ChunkCoordinatesSearchCenter center, double maxDistance, Optional<Structure> optionalStructureType);

    interface ChunkCoordinatesForStructures {

        interface ChunkCoordinatesSearchCenter {

            static ChunkCoordinatesSearchCenter get(Entity entity) {
                return null;
            }

            static ChunkCoordinatesSearchCenter get(Location location) {
                return null;
            }

        }

    }

    interface MartijnsStructure {

        Structure getType();

        Optional<String> getTemplateName();

        Optional<Double> getDistancePiecewise(MartijnsStructure other);

    }

    interface MartijnsStructurePiece {

        MartijnsStructure getParent();

        Optional<String> getName();

    }

    final class Stub implements StructureManager {

        private static final Stub INSTANCE = new Stub();

        @Override
        public Optional<MartijnsStructurePiece> getClosestStructurePieceDefault(final ChunkCoordinatesForStructures.ChunkCoordinatesSearchCenter center, final double maxSearchDistance, final Optional<Structure> optionalStructureType) {
            return Optional.empty();
        }

        @Override
        public boolean isInsideStructurePiece(final ChunkCoordinatesForStructures.ChunkCoordinatesSearchCenter center, final Optional<Structure> optionalStructureType) {
            return false;
        }

        @Override
        public boolean isInsideStructurePiece(final ChunkCoordinatesForStructures.ChunkCoordinatesSearchCenter center, final Optional<Structure> optionalStructureType, final String structurePieceName) {
            return false;
        }

        @Override
        public boolean isInsideStructurePieceWithStructureTemplateName(final ChunkCoordinatesForStructures.ChunkCoordinatesSearchCenter center, final Optional<Structure> optionalStructureType, final String structureTemplateName) {
            return false;
        }

        @Override
        public boolean isNearStructurePiece(final ChunkCoordinatesForStructures.ChunkCoordinatesSearchCenter center, final double maxDistance, final Optional<Structure> optionalStructureType) {
            return false;
        }

    }

}
