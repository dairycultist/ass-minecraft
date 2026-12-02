import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder;

import java.util.Random;

public abstract class TileMeshProvider implements Tile.MetadataRequester {

    // For consistency, all TileMeshProviders should try to implement a constructor with this prototype.
    public TileMeshProvider(TextureAtlas.AtlasRegion[] regions) {
    }

    /** Appends into a chunk mesh a tile mesh at local coordinates. The random parameter is initialized with a seed
     * corresponding to the global position of the tile (e.g. it'll be the same with every remesh of the same tile
     * at the same global position).
     * 
     * localX/Y/Z are relative to the mesh being built
     * 
     * tileInstance gives us (among other things):
     *   globalX/Y/Z for polling the tileWorld for information about this tile's neighborhood (you should
     *     only really do 1 block away since that's all that chunk dirtying is expecting)
     *   the tile's metadata
     *   the Tile, which tells us how to parse the metadata
     */
    public abstract void appendToBuilder(MeshPartBuilder builder,
                                        int localX, int localY, int localZ,
                                        TileWorld.TileInstance tileInstance,
                                        TileWorld tileWorld,
                                        Random random);
    
    /** Can adjacent blocks on that side cull their adjacent geometry without visual artefacts? */
    public abstract boolean isSideOcclusive(TileWorld.TileInstance instance, Tile.Side side);
}
