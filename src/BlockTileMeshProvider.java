import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder;

import java.util.Random;
import java.util.TreeSet;

public class BlockTileMeshProvider extends TileMeshProvider {

    private final float u0, v0, u1, v1;

    public BlockTileMeshProvider(TextureAtlas.AtlasRegion[] regions) {
        super(regions);

        this.u0 = regions[0].getU();
        this.v0 = regions[0].getV();
        this.u1 = regions[0].getU2();
        this.v1 = regions[0].getV2();
    }

    public void requestMetadata(TreeSet<Tile.MetadataLabel> set) {

        set.add(Tile.MetadataLabel.XYZ_6_ROTATION);
        set.add(Tile.MetadataLabel.XZ_2_ROTATION); // just for testing, this mesh provider won't actually be requesting metadata
    }

    public void appendToBuilder(MeshPartBuilder builder,
                                int localX, int localY, int localZ,
                                TileWorld.TileInstance tileInstance,
                                TileWorld tileWorld,
                                Random random) {

        MeshPartBuilder.VertexInfo c00 = new MeshPartBuilder.VertexInfo();
        MeshPartBuilder.VertexInfo c01 = new MeshPartBuilder.VertexInfo();
        MeshPartBuilder.VertexInfo c11 = new MeshPartBuilder.VertexInfo();
        MeshPartBuilder.VertexInfo c10 = new MeshPartBuilder.VertexInfo();

        c00.setUV(u0, v0);
        c01.setUV(u0, v1);
        c11.setUV(u1, v1);
        c10.setUV(u1, v0);

        // add faces, assuming the tile in that direction does not have a solid side in our direction
        TileWorld.TileInstance instance;

        // +y
        instance = tileWorld.getTileInstanceNullable(tileInstance.x, tileInstance.y + 1, tileInstance.z);

        if (instance == null || !instance.isSideOcclusive(instance, Tile.Side.NEG_Y)) {

            c00.setPos(localX + 0, localY + 1, localZ + 0);
            c01.setPos(localX + 0, localY + 1, localZ + 1);
            c11.setPos(localX + 1, localY + 1, localZ + 1);
            c10.setPos(localX + 1, localY + 1, localZ + 0);

            c00.setNor(0, 1, 0);
            c01.setNor(0, 1, 0);
            c11.setNor(0, 1, 0);
            c10.setNor(0, 1, 0);

            builder.rect(c00, c01, c11, c10);
        }

        // -y
        instance = tileWorld.getTileInstanceNullable(tileInstance.x, tileInstance.y - 1, tileInstance.z);

        if (instance == null || !instance.isSideOcclusive(instance, Tile.Side.POS_Y)) {

            c00.setPos(localX + 0, localY, localZ + 0);
            c01.setPos(localX + 1, localY, localZ + 0);
            c11.setPos(localX + 1, localY, localZ + 1);
            c10.setPos(localX + 0, localY, localZ + 1);

            c00.setNor(0, -1, 0);
            c01.setNor(0, -1, 0);
            c11.setNor(0, -1, 0);
            c10.setNor(0, -1, 0);

            builder.rect(c00, c01, c11, c10);
        }

        // +x
        instance = tileWorld.getTileInstanceNullable(tileInstance.x + 1, tileInstance.y, tileInstance.z);

        if (instance == null || !instance.isSideOcclusive(instance, Tile.Side.NEG_X)) {
            c00.setPos(localX + 1, localY + 1, localZ + 1);
            c01.setPos(localX + 1, localY + 0, localZ + 1);
            c11.setPos(localX + 1, localY + 0, localZ + 0);
            c10.setPos(localX + 1, localY + 1, localZ + 0);

            c00.setNor(1, 0, 0);
            c01.setNor(1, 0, 0);
            c11.setNor(1, 0, 0);
            c10.setNor(1, 0, 0);

            builder.rect(c00, c01, c11, c10);
        }

        // -x
        instance = tileWorld.getTileInstanceNullable(tileInstance.x - 1, tileInstance.y, tileInstance.z);

        if (instance == null || !instance.isSideOcclusive(instance, Tile.Side.POS_X)) {

            c00.setPos(localX, localY + 1, localZ + 0);
            c01.setPos(localX, localY + 0, localZ + 0);
            c11.setPos(localX, localY + 0, localZ + 1);
            c10.setPos(localX, localY + 1, localZ + 1);

            c00.setNor(-1, 0, 0);
            c01.setNor(-1, 0, 0);
            c11.setNor(-1, 0, 0);
            c10.setNor(-1, 0, 0);

            builder.rect(c00, c01, c11, c10);
        }

        // +z
        instance = tileWorld.getTileInstanceNullable(tileInstance.x, tileInstance.y, tileInstance.z + 1);

        if (instance == null || !instance.isSideOcclusive(instance, Tile.Side.NEG_Z)) {

            c00.setPos(localX + 0, localY + 1, localZ + 1);
            c01.setPos(localX + 0, localY + 0, localZ + 1);
            c11.setPos(localX + 1, localY + 0, localZ + 1);
            c10.setPos(localX + 1, localY + 1, localZ + 1);

            c00.setNor(0, 0, 1);
            c01.setNor(0, 0, 1);
            c11.setNor(0, 0, 1);
            c10.setNor(0, 0, 1);

            builder.rect(c00, c01, c11, c10);
        }

        // -z
        instance = tileWorld.getTileInstanceNullable(tileInstance.x, tileInstance.y, tileInstance.z - 1);

        if (instance == null || !instance.isSideOcclusive(instance, Tile.Side.POS_Z)) {

            c00.setPos(localX + 1, localY + 1, localZ);
            c01.setPos(localX + 1, localY + 0, localZ);
            c11.setPos(localX + 0, localY + 0, localZ);
            c10.setPos(localX + 0, localY + 1, localZ);

            c00.setNor(0, 0, -1);
            c01.setNor(0, 0, -1);
            c11.setNor(0, 0, -1);
            c10.setNor(0, 0, -1);

            builder.rect(c00, c01, c11, c10);
        }
    }

    public boolean isSideOcclusive(TileWorld.TileInstance instance, Tile.Side side) {
        return true;
    }
}

