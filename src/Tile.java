import java.util.TreeSet;

public class Tile {

    public enum Side {
        POS_X, POS_Y, POS_Z, NEG_X, NEG_Y, NEG_Z
    }

    // when you want to look up metadata in a metadata short, you use these as a key
    // to poll where and how long that key's subsection is in the metadata short.
    // These determine the length and the intended function of the bits, but not the
    // position (instead determined when the tile is loaded by the modloader)
    // TODO items will also have metadata but like a separate one
    public enum MetadataLabel {
        XZ_2_ROTATION, XYZ_3_ROTATION, XZ_4_ROTATION, XYZ_6_ROTATION
    }

    public interface MetadataRequester {

        // things like models and tilelogics implement this to tell the modloader "hey make
        // sure to have this tile register this metadata to itself, I'm gonna be using it".
        // uses TreeSet because of automatic sorting and automatic no duplicates
        public void requestMetadata(TreeSet<MetadataLabel> set);
    }

    // Mappings from MetadataLabel to bit positions/lengths in the metadata short for
    // this tile. TileInstances use this to know how to manipulate their own metadata.
    public final int[][] metadataLabelToSubsection; // int[MetadataLabel.count][2]

    // the string ID. Air is always null. This is technically a "bare ID" because it
    // doesn't (shouldn't!) have a metadata suffix.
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

    public Tile(String bareId, short index, MetadataLabel[] metadataLabels, TileMeshProvider meshProvider) {

        this.id = bareId;
        this.index = index;
        this.meshProvider = meshProvider;

        this.metadataLabelToSubsection = new int[MetadataLabel.values().length][2];

        // TODO initialize metadataLabelToSubsection using metadataLabels. should be deterministic
        // so that the same array (assumed to be sorted) results in the same mapping (allowing you
        // to refer to metadata by just a single short value)
        if (metadataLabels != null) {

            System.out.println(index + " is requesting metadataLabels:");

            for (MetadataLabel label : metadataLabels) {
                
                System.out.println(label.name());
            }
        }
    }

    public short getMetadataBits(MetadataLabel metadataLabel) {

        // TODO implement; e.g. if metadata is 1011 and "size" maps to the second byte with length 2, it returns 01

        // make sure to handle the case where length is 0 (i.e. the label isn't used for this tile)

        return 0;
    }
}
