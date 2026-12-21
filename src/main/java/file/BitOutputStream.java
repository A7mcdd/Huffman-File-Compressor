package file;

import java.io.IOException;
import java.io.OutputStream;

public class BitOutputStream {
    private OutputStream output;
    private int currentByte;
    private int bitCount;

    public BitOutputStream(OutputStream output) {
        this.output = output;
        currentByte = 0;
        bitCount = 0;
    }

    private void flushByte() throws IOException {
        output.write(currentByte);
        //reset for next byte
        currentByte = 0;
        bitCount = 0;
    }

    //time: O(1), space: O(1)
    public void writeBit(int bit) throws IOException {
        if (bit != 0 && bit != 1)
            throw new IllegalArgumentException("invalid bit");

        //shift left & add new bit
        currentByte = (currentByte << 1) | bit;
        bitCount++;

        //full byte
        if (bitCount == 8)
            flushByte();
    }

    //time: O(n), space: O(1)
    public void writeCode(String code) throws IOException {
        if (code == null) throw new IllegalArgumentException("invalid code");

        for (int i = 0; i < code.length(); i++) {
            int bit = code.charAt(i) - '0';
            writeBit(bit);
        }
    }

    //add padding to the last byte
    public void finish() throws IOException {
        if (bitCount > 0) {
            currentByte = currentByte << (8 - bitCount);
            flushByte();
        }
        output.flush();
    }


}
