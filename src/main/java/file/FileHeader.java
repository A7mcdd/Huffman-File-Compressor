package file;

import model.HuffmanNode;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class FileHeader {
    private static final int MAGIC = 0x48554646; //HUFF
    private static final int VERSION = 1;

    private long originalSize;
    private String extension;
    private int uniqueBytes;
    private HuffmanNode root;
    private int leafCount;

    public FileHeader(long originalSize, String extension, int uniqueBytes, HuffmanNode root) {
        this.originalSize = originalSize;
        this.extension = extension;
        this.uniqueBytes = uniqueBytes;
        this.root = root;
    }

    private FileHeader() {
    }

    //time: O(k), space: O(h)
    private void writeTree(HuffmanNode node, BitOutputStream writer)throws IOException {
        //leaf -> 1 + byte value
        if (node.isLeaf()) {
            writer.writeBit(1);

            int value = node.getValue();
            for (int i = 7; i >= 0; i--) {
                writer.writeBit((value >> i) & 1);
            }
            return;
        }
        //internal node -> 0
        writer.writeBit(0);

        //preorder traversal
        writeTree(node.getLeft(), writer);
        writeTree(node.getRight(), writer);
    }

    //time: O(k + e), space: O(h + e)
    public void write(DataOutputStream output) throws IOException {
        validate();
        byte[] extensionBytes = extension.getBytes(StandardCharsets.UTF_8);

        //file signature & version
        output.writeInt(MAGIC);
        output.writeByte(VERSION);

        //original file information
        output.writeLong(originalSize);
        output.writeShort(extensionBytes.length);
        output.write(extensionBytes);
        //
        output.writeShort(uniqueBytes);

        //write the tree
        if (root != null) {
            BitOutputStream writer = new BitOutputStream(output);
            writeTree(root, writer);
            writer.finish();
        }
    }

    public long getHeaderSize() {
        int extensionSize = extension.getBytes(StandardCharsets.UTF_8).length;

        int treeSize = 0;
        if (uniqueBytes > 0) {
            int treeBits = 10 * uniqueBytes - 1;
            treeSize = (treeBits + 7) / 8;//convert bits to bytes
        }
        return 17L + extensionSize + treeSize;
    }

    //time: O(k), space: O(h)
    private HuffmanNode readTree(BitInputStream reader,boolean[] seen, int depth) throws IOException {

        //check maximum tree depth
        if (depth >= uniqueBytes)throw new IOException("invalid tree depth");

        int bit = reader.readBit();

        if (bit == -1) throw new EOFException("incomplete tree");

        //read leaf
        if (bit == 1) {
            int value = 0;
            //read the byte value
            for (int i = 0; i < 8; i++) {
                int nextBit = reader.readBit();

                if (nextBit == -1)throw new EOFException("incomplete byte");
                value = (value << 1) | nextBit;
            }

            //check duplicate bytes
            if (seen[value]) throw new IOException("duplicate byte");

            seen[value] = true;
            leafCount++;

            if (leafCount > uniqueBytes)throw new IOException("too many leaves");

            return new HuffmanNode(value, 0);
        }

        //rebuild left & right subtrees
        HuffmanNode left = readTree(reader, seen, depth + 1);
        HuffmanNode right = readTree(reader, seen, depth + 1);

        return new HuffmanNode(left, right);
    }
    //time: O(k + e), space: O(k + e)
    public static FileHeader read(DataInputStream input)throws IOException {

        //check file signature
        if (input.readInt() != MAGIC)
            throw new IOException("invalid file format");

        if (input.readUnsignedByte() != VERSION)
            throw new IOException("unsupported version");

        FileHeader header = new FileHeader();
        header.originalSize = input.readLong();

        //read extension
        int length = input.readUnsignedShort();
        byte[] extensionBytes = new byte[length];

        input.readFully(extensionBytes);
        header.extension = new String(extensionBytes, StandardCharsets.UTF_8);
        header.uniqueBytes = input.readUnsignedShort();
        header.validateInfo();

        //read the tree
        if (header.uniqueBytes > 0) {
            BitInputStream reader = new BitInputStream(input);
            boolean[] seen = new boolean[256];

            header.leafCount = 0;
            header.root = header.readTree(reader, seen, 0);
            if (header.leafCount != header.uniqueBytes)throw new IOException("invalid leaf count");
        }
        return header;
    }

    private void validateInfo() throws IOException {

        if (originalSize < 0)
            throw new IOException("invalid original size");

        if (uniqueBytes < 0 || uniqueBytes > 256)
            throw new IOException("invalid unique bytes");

        if (uniqueBytes > originalSize)
            throw new IOException("invalid byte count");

        if (originalSize > 0 && uniqueBytes == 0)
            throw new IOException("missing tree");

        if (extension == null)
            throw new IOException("invalid extension");
    }

    private void validate() throws IOException {

        validateInfo();

        if (uniqueBytes == 0 && root != null)
            throw new IOException("unexpected tree");

        if (uniqueBytes > 0 && root == null)
            throw new IOException("missing tree");
    }


    public long getOriginalSize() {
        return originalSize;
    }

    public String getExtension() {
        return extension;
    }

    public int getUniqueBytes() {
        return uniqueBytes;
    }

    public HuffmanNode getRoot() {
        return root;
    }
}
