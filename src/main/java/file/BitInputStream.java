package file;

import java.io.IOException;
import java.io.InputStream;

public class BitInputStream {
    private InputStream input;
    private int currentByte;
    private int bitsRemaining;

    public BitInputStream(InputStream input) {
        this.input = input;
        currentByte = 0;
        bitsRemaining = 0;
    }

    private boolean loadByte() throws IOException {
        currentByte = input.read();

        if (currentByte == -1)//end of file
            return false;
        bitsRemaining = 8;

        return true;
    }

    //time: O(1), space: O(1)
    public int readBit() throws IOException {
        if (bitsRemaining == 0) {
            if (!loadByte())
                return -1;
        }
        bitsRemaining--;

        //extract the next bit
        return (currentByte >> bitsRemaining) & 1;
    }

}
