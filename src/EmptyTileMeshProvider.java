import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder;

import java.util.Random;
import java.util.TreeSet;

public class EmptyTileMeshProvider extends TileMeshProvider {

    public EmptyTileMeshProvider(TextureAtlas.AtlasRegion[] regions) {
        super(regions);
    }

    public void appendToBuilder(MeshPartBuilder builder,
                                int localX, int localY, int localZ,
                                TileWorld.TileInstance tileInstance,
                                TileWorld tileWorld,
                                Random random) {
    }

    public boolean isSideOcclusive(TileWorld.TileInstance instance, Tile.Side side) {
        return false;
    }

    public void requestMetadata(TreeSet<Tile.MetadataLabel> set) {
    }
}

