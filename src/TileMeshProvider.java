import com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder;

import java.util.Random;

public abstract class TileMeshProvider {

    /** Appends into a chunk mesh a tile mesh at local coordinates. The random parameter is initialized with a seed
     * corresponding to the global position of the tile (e.g. it'll be the same with every remesh of the same tile
     * at the same global position).
     * 
     * localX/Y/Z are relative to the mesh being built
     * globalX/Y/Z are for polling the tileWorld for more information about this tile (i.e. metadata) or its neighborhood
     */
    public abstract void appendToBuilder(MeshPartBuilder builder,
                                        int localX, int localY, int localZ,
                                        int globalX, int globalY, int globalZ,
                                        TileWorld tileWorld,
                                        Random random);
    
    /** Can adjacent blocks on that side cull their adjacent geometry without visual artefacts? */
    public abstract boolean isSideOcclusive(TileWorld.TileInstance instance, Tile.Side side);
}
