import com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder;

import java.util.Random;

public class EmptyTileMeshProvider extends TileMeshProvider {

    public void appendToBuilder(MeshPartBuilder builder,
                                int localX, int localY, int localZ,
                                int globalX, int globalY, int globalZ,
                                TileWorld tileWorld,
                                Random random) {
    }

    public boolean isSideOcclusive(TileWorld.TileInstance instance, Tile.Side side) {
        return false;
    }
}

