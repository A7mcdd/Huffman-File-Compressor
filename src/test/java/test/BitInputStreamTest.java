package test;

import file.BitInputStream;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

public class BitInputStreamTest {

    private BitInputStream createReader(byte[] data) {
        ByteArrayInputStream input = new ByteArrayInputStream(data);
        return new BitInputStream(input);
    }

    private String readBits(BitInputStream reader, int count)
            throws IOException {

        StringBuilder bits = new StringBuilder();

        for (int i = 0; i < count; i++) {
            int bit = reader.readBit();

            if (bit == -1)
                break;

            bits.append(bit);
        }

        return bits.toString();
    }

    @Test
    void testEmptyInput() throws IOException {
        BitInputStream reader = createReader(new byte[0]);

        assertEquals(-1, reader.readBit());
    }

    @Test
    void testSingleByte() throws IOException {
        BitInputStream reader = createReader(new byte[]{(byte) 179});

        assertEquals("10110011", readBits(reader, 8));
        assertEquals(-1, reader.readBit());
    }

    @Test
    void testAllZeros() throws IOException {
        BitInputStream reader = createReader(new byte[]{0});

        assertEquals("00000000", readBits(reader, 8));
        assertEquals(-1, reader.readBit());
    }

    @Test
    void testAllOnes() throws IOException {
        BitInputStream reader = createReader(new byte[]{(byte) 255});

        assertEquals("11111111", readBits(reader, 8));
        assertEquals(-1, reader.readBit());
    }

    @Test
    void testMultipleBytes() throws IOException {
        byte[] data = {(byte) 170, (byte) 240};

        BitInputStream reader = createReader(data);

        assertEquals("1010101011110000", readBits(reader, 16));
        assertEquals(-1, reader.readBit());
    }

    @Test
    void testFirstBit() throws IOException {
        BitInputStream reader = createReader(new byte[]{(byte) 128});

        //10000000
        assertEquals(1, reader.readBit());
        assertEquals("0000000", readBits(reader, 7));
    }

    @Test
    void testLastBit() throws IOException {
        BitInputStream reader = createReader(new byte[]{1});

        //00000001
        assertEquals("0000000", readBits(reader, 7));
        assertEquals(1, reader.readBit());
        assertEquals(-1, reader.readBit());
    }

    @Test
    void testByteBoundary() throws IOException {
        byte[] data = {(byte) 255, 0};

        BitInputStream reader = createReader(data);

        assertEquals("11111111", readBits(reader, 8));
        assertEquals(0, reader.readBit());
        assertEquals("0000000", readBits(reader, 7));

        assertEquals(-1, reader.readBit());
    }

    @Test
    void testRepeatedEndOfFile() throws IOException {
        BitInputStream reader = createReader(new byte[]{10});

        readBits(reader, 8);

        assertEquals(-1, reader.readBit());
        assertEquals(-1, reader.readBit());
        assertEquals(-1, reader.readBit());
    }

    @Test
    void testAllByteValues() throws IOException {

        byte[] data = new byte[256];

        for (int i = 0; i < 256; i++) {
            data[i] = (byte) i;
        }

        BitInputStream reader = createReader(data);

        for (int i = 0; i < 256; i++) {

            //rebuild the byte from its bits
            int value = 0;

            for (int j = 0; j < 8; j++) {
                int bit = reader.readBit();

                assertNotEquals(-1, bit);

                value = (value << 1) | bit;
            }

            assertEquals(i, value);
        }

        assertEquals(-1, reader.readBit());
    }

    @Test
    void testLeadingZeros() throws IOException {
        BitInputStream reader = createReader(new byte[]{5});

        assertEquals("00000101", readBits(reader, 8));
    }

    @Test
    void testLargeInput() throws IOException {
        byte[] data = new byte[10000];

        BitInputStream reader = createReader(data);

        int count = 0;
        int bit;

        while ((bit = reader.readBit()) != -1) {
            assertEquals(0, bit);
            count++;
        }

        assertEquals(80000, count);
    }
}