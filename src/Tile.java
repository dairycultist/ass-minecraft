
public class Tile {

    public enum Side {
        POS_X, POS_Y, POS_Z, NEG_X, NEG_Y, NEG_Z
    }

    // TODO store mappings from metadata id string to bit positions/lengths in the metadata short generated at mod load
    // TODO there are some reserved strings (like XZ_2_ROTATION, XYZ_3_ROTATION, XZ_4_ROTATION, XYZ_6_ROTATION)
    //      (the reservation is for its function not its position in the metadata short)
    // TODO also you can reference a thingy alongside a metadata by doing mymod/myblock/12 <- the metadata

    // the string ID. Air is always null
    public final String id;

    // the internal representation of the Tile, for storing in chunks and stuff. use its
    // string ID for everything else. Air is always 0
    public final short index;

    // each Tile instance has-a TileMeshProvider instance that determines how
    // that Tile will be added to the chunk mesh. TileMeshProviders determine the mesh
    // shape; they can take in information about the Tile during construction (e.g.
    // texture atlas index) which lets you use the same class for multiple tiles
    public final TileMeshProvider meshProvider;

    // TODO collisionProvider (one method that takes in an entity + a TileInstance (so you get position and metadata) and returns a boolean)

    public Tile(String id, short index, TileMeshProvider meshProvider) {
        this.id = id;
        this.index = index;
        this.meshProvider = meshProvider;
    }
}
