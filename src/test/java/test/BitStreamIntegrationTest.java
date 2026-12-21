package test;

import file.BitInputStream;
import file.BitOutputStream;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

public class BitStreamIntegrationTest {

    private void checkBits(String bits) throws IOException {

        //write bits
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        BitOutputStream writer = new BitOutputStream(output);

        writer.writeCode(bits);
        writer.finish();

        byte[] data = output.toByteArray();

        //check stored size
        int expectedSize = (bits.length() + 7) / 8;

        assertEquals(expectedSize, data.length);

        //read bits
        ByteArrayInputStream input = new ByteArrayInputStream(data);
        BitInputStream reader = new BitInputStream(input);

        for (int i = 0; i < bits.length(); i++) {

            int expected = bits.charAt(i) - '0';
            int actual = reader.readBit();

            assertEquals(expected, actual);
        }

        //check padding
        int padding = (8 - bits.length() % 8) % 8;

        for (int i = 0; i < padding; i++) {
            assertEquals(0, reader.readBit());
        }

        assertEquals(-1, reader.readBit());
    }

    @Test
    void testEmptyBits() throws IOException {
        checkBits("");
    }

    @Test
    void testSingleBit() throws IOException {
        checkBits("1");
        checkBits("0");
    }

    @Test
    void testFullByte() throws IOException {
        checkBits("10110011");
    }

    @Test
    void testMultipleBytes() throws IOException {
        checkBits("101010101111000011001100");
    }

    @Test
    void testPadding() throws IOException {
        checkBits("101");
        checkBits("11001");
        checkBits("1010101");
    }

    @Test
    void testByteBoundary() throws IOException {
        checkBits("1111111");
        checkBits("11111111");
        checkBits("111111111");
    }

    @Test
    void testHuffmanCodes() throws IOException {
        checkBits("010110011111011100");
    }

    @Test
    void testAllPaddingLengths() throws IOException {

        StringBuilder bits = new StringBuilder();

        for (int i = 0; i < 32; i++) {
            bits.append(i % 2);

            checkBits(bits.toString());
        }
    }

    @Test
    void testLargeSequence() throws IOException {

        StringBuilder bits = new StringBuilder();

        for (int i = 0; i < 100000; i++) {
            bits.append(i % 2);
        }

        checkBits(bits.toString());
    }
}