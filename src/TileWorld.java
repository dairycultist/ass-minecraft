import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.VertexAttributes.Usage;
import com.badlogic.gdx.math.collision.BoundingBox;
import com.badlogic.gdx.utils.Disposable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

/**
 * abstracts away chunks so you can just think about tile positions and not chunk boundaries and chunk spawning and stuff
 * 
 * also abstracts away the internal representation of tiles, i.e. setting a tile takes in a string ID ("mymod:coolblock") instead
 * of the automatically generated numerical one (plus separate values for metadata), and getting a tile returns a TileInstance
 */
public class TileWorld implements Disposable {

    // TODO
    // - tile raycasting (not that hard)
    // - ensuring tiles that change on a chunk boundary also dirty the adjacent chunk (ezpz)

    private ArrayList<Chunk> chunks;
    private final Iterable<ModelInstance> iter;

    public TileWorld() {

        chunks = new ArrayList<Chunk>();

        iter = new Iterable<ModelInstance>() {

            @Override
            public Iterator<ModelInstance> iterator() {

                return new Iterator<ModelInstance>() {

                    int i = 0;

                    @Override
                    public boolean hasNext() {
                        return i < chunks.size();
                    }

                    @Override
                    public ModelInstance next() {
                        return chunks.get(i++).instance;
                    }
                };
            }
        };
    }

    // TODO expose helper for raycasting tiles

    public boolean collidesWithEntity(Entity entity) {

        BoundingBox aabb = entity.getBoundingBox();

        int minX = (int) Math.floor(aabb.min.x), minY = (int) Math.floor(aabb.min.y), minZ = (int) Math.floor(aabb.min.z);
        int maxX = (int) Math.floor(aabb.max.x), maxY = (int) Math.floor(aabb.max.y), maxZ = (int) Math.floor(aabb.max.z);

        for (int y = minY; y <= maxY; y++) {
            for (int z = minZ; z <= maxZ; z++) {
                for (int x = minX; x <= maxX; x++) {
            
                    if (getTileInstance(x, y, z).tile.id != null) // TEMP, for now any tile that isn't air is fully solid
                        return true;
                }
            }
        }

        return false;
    }

    /** spawns (maybe queues for spawning) in chunks that are within blockDistance
     * of the global position, and despawns chunks outside of it
     * */
    public void focusAround(int globalX, int globalY, int globalZ, int blockDistance) {

    }

    /** Returns a TileInstance representing the tile at the given global position.
     * May create a chunk to accomodate the tile, as TileInstances are also used for
     * setting tiles which requires they belong to a chunk.
    */
    public TileInstance getTileInstance(int globalX, int globalY, int globalZ) {

        Chunk chunk = getChunkThatContains(globalX, globalY, globalZ);

        if (chunk == null) {
            
            chunk = new Chunk(
                this,
                Math.floorDiv(globalX, Chunk.CHUNK_DIM),
                Math.floorDiv(globalY, Chunk.CHUNK_DIM),
                Math.floorDiv(globalZ, Chunk.CHUNK_DIM)
            );
            
            chunks.add(chunk);
        }
        
        return chunk.globalGet(globalX, globalY, globalZ);
    }

    /** Returns a TileInstance representing the tile at the given global position.
     * Will NOT create a chunk to accomodate the tile, returning null if the global
     * position does not belong to a chunk.
     * 
     * Useful for when you're iterating over the list of chunks, since you're not
     * allowed to modify the array then.
    */
    public TileInstance getTileInstanceNullable(int globalX, int globalY, int globalZ) {

        Chunk chunk = getChunkThatContains(globalX, globalY, globalZ);

        if (chunk == null)
            return null;
        
        return chunk.globalGet(globalX, globalY, globalZ);
    }

    private Chunk getChunkThatContains(int globalX, int globalY, int globalZ) {

        for (Chunk chunk : chunks) {

            if (chunk.contains(globalX, globalY, globalZ))
                return chunk;
        }

        return null;
    }

    public void remeshDirtyChunks() {

        for (Chunk chunk : chunks) {

            if (chunk.dirty) {

                chunk.remesh();
                chunk.dirty = false;
            }
        }
    }

    /** returns an iterable you can iterate over to draw all the model instances of this tile world */
    public Iterable<ModelInstance> modelInstances() {
        return iter;
    }

    @Override
    public void dispose() {
        
        for (Chunk chunk : chunks)
            chunk.dispose();
    }

    private static int globalToTileIndex(int globalX, int globalY, int globalZ) {

        // localify the coordinates
        globalX = Math.floorMod(globalX, Chunk.CHUNK_DIM);
        globalY = Math.floorMod(globalY, Chunk.CHUNK_DIM);
        globalZ = Math.floorMod(globalZ, Chunk.CHUNK_DIM);

        return localToTileIndex(globalX, globalY, globalZ);
    }

    private static int localToTileIndex(int localX, int localY, int localZ) {

        return (localX + localZ * Chunk.CHUNK_DIM + localY * Chunk.CHUNK_DIM * Chunk.CHUNK_DIM) * Chunk.TILE_INTERNAL_SIZE;
    }

    /** cubic chunks, with block data ordered x,z,y
     * there is a slight problem which is that Mesh(Part)Builder only supports 2^16 vertices.
     * we might want to switch to manually constructing the mesh but for now I don't care
    */
    private class Chunk implements Disposable {

        static final int CHUNK_DIM = 8;
        static final int TILE_INTERNAL_SIZE = 2;

        Model model;
        ModelInstance instance;
        short[] tileData; // each entry is a short[TILE_INTERNAL_SIZE] storing the tile's index (and TODO metadata)
        boolean dirty;
        final TileWorld world;
        final int x, y, z; // global block coordinates

        Chunk(TileWorld world, int chunkX, int chunkY, int chunkZ) {

            this.world = world;
            x = chunkX * CHUNK_DIM;
            y = chunkY * CHUNK_DIM;
            z = chunkZ * CHUNK_DIM;

            tileData = new short[CHUNK_DIM * CHUNK_DIM * CHUNK_DIM * TILE_INTERNAL_SIZE];

            model = new Model(); // remesh disposes the existing model before remeshing, so give it one now so we don't NullPointerException
            instance = new ModelInstance(model); // so drawing doesn't give a NullPointerException
        }

        TileInstance globalGet(int globalX, int globalY, int globalZ) {

            int startIndex = globalToTileIndex(globalX, globalY, globalZ);

            return new TileInstance(this, globalX, globalY, globalZ, ModLoader.tiles[tileData[startIndex]], tileData[startIndex + 1]);
        }

        TileInstance localGet(int localX, int localY, int localZ) {

            int startIndex = localToTileIndex(localX, localY, localZ);

            return new TileInstance(this, localX + this.x, localY + this.y, localZ + this.z, ModLoader.tiles[tileData[startIndex]], tileData[startIndex + 1]);
        }

        /** Sets based on the way tileData is stored raw, rather than through a TileInstance (not suited for this internal stuff). */
        void globalSetRaw(short tileId, short metadata, int globalX, int globalY, int globalZ) {

            int startIndex = globalToTileIndex(globalX, globalY, globalZ);

            tileData[startIndex]     = tileId;
            tileData[startIndex + 1] = metadata;
        }

        boolean contains(int globalX, int globalY, int globalZ) {

            return globalX >= x && globalY >= y && globalZ >= z
                && globalX < x + CHUNK_DIM
                && globalY < y + CHUNK_DIM
                && globalZ < z + CHUNK_DIM;
        }

        void remesh() {

            ModelBuilder modelBuilder = new ModelBuilder();
            modelBuilder.begin();

            MeshPartBuilder meshBuilder = modelBuilder.part(
                "terrain",
                GL20.GL_TRIANGLES,
                Usage.Position | Usage.Normal | Usage.TextureCoordinates,
                ModLoader.tileMaterial
            );

            Random random = new Random();

            for (int y = 0; y < CHUNK_DIM; y++) {
                for (int z = 0; z < CHUNK_DIM; z++) {
                    for (int x = 0; x < CHUNK_DIM; x++) {

                        random.setSeed(x * 3 + y * 5 + z * 7);

                        TileInstance instance = localGet(x, y, z);

                        instance.tile.meshProvider.appendToBuilder(
                            meshBuilder,
                            x, y, z,
                            instance,
                            world,
                            random
                        );
                    }
                }
            }

            model.dispose();
            model = modelBuilder.end();
            instance = new ModelInstance(model, x, y, z);
        }

        @Override
        public void dispose() {
            model.dispose();
        }
    }

    /** returned by stuff like TileWorld raycasting, makes manipulating the TileWorld faster */
    public class TileInstance {

        public final int x, y, z; // global

        private Tile tile;
        private short metadata;
        private final Chunk source;

        /** Make sure the tile parameter is the actual tile at the global position in the source chunk. */
        private TileInstance(Chunk source, int globalX, int globalY, int globalZ, Tile tile, short metadata) {

            this.source = source;
            this.x = globalX;
            this.y = globalY;
            this.z = globalZ;
            this.tile = tile;
            this.metadata = metadata;
        }

        public Tile getTile() {
            return tile;
        }

        public short getMetadata() {
            return metadata;
        }

        // a helper since instance.getTile().meshProvider.isSideOcclusive(...) is so long
        public boolean isSideOcclusive(TileInstance instance, Tile.Side side) {
            return tile.meshProvider.isSideOcclusive(instance, side);
        }

        /** Sets the tile represented by this TileInstance to the Tile with the given id,
         * and also sets its metadata.
         * After calling this function, at least 1 chunk will be dirty.
         * 
         * bareID means the Tile ID but without a metadata at the end (i.e. mod/tile, not mod/tile/1)
         */
        public void setTile(String bareId, short metadata) {

            tile = ModLoader.idToTile.get(bareId);
            this.metadata = metadata;

            source.globalSetRaw(tile.index, metadata, x, y, z);
            source.dirty = true;

            // TODO dirty adjacent chunk if we're on the edge of this chunk (since dynamic meshing
            // TODO requests that a block update should affect the 3x3 neighborhood around it)
        }

        public void setTile(String id) {

            String[] parts = id.split("/");

            if (parts.length == 2) {
                // metadata defaults to 0 if it isn't specified in the id (i.e. the id is bare)
                setTile(id, (short) 0);
            } else {
                setTile(parts[0] + "/" + parts[1], Short.parseShort(parts[2]));
            }
        }
    }

}
