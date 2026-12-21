package test;

import file.BitOutputStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

public class BitOutputStreamTest {

    private ByteArrayOutputStream output;
    private BitOutputStream writer;

    @BeforeEach
    void setUp() {
        output = new ByteArrayOutputStream();
        writer = new BitOutputStream(output);
    }

    @Test
    void testEmptyOutput() throws IOException {
        writer.finish();

        assertEquals(0, output.size());
    }

    @Test
    void testSingleOne() throws IOException {
        writer.writeBit(1);
        writer.finish();

        byte[] data = output.toByteArray();

        assertEquals(1, data.length);
        assertEquals(128, data[0] & 0xFF);
    }

    @Test
    void testSingleZero() throws IOException {
        writer.writeBit(0);
        writer.finish();

        byte[] data = output.toByteArray();

        assertEquals(1, data.length);
        assertEquals(0, data[0] & 0xFF);
    }

    @Test
    void testFullByte() throws IOException {
        writer.writeCode("10110011");
        writer.finish();

        byte[] data = output.toByteArray();

        assertEquals(1, data.length);
        assertEquals(179, data[0] & 0xFF);
    }

    @Test
    void testAllOnes() throws IOException {
        writer.writeCode("11111111");
        writer.finish();

        byte[] data = output.toByteArray();

        assertEquals(1, data.length);
        assertEquals(255, data[0] & 0xFF);
    }

    @Test
    void testAllZeros() throws IOException {
        writer.writeCode("00000000");
        writer.finish();

        byte[] data = output.toByteArray();

        assertEquals(1, data.length);
        assertEquals(0, data[0] & 0xFF);
    }

    @Test
    void testPadding() throws IOException {
        writer.writeCode("101");
        writer.finish();

        byte[] data = output.toByteArray();

        //101 -> 10100000
        assertEquals(1, data.length);
        assertEquals(160, data[0] & 0xFF);
    }

    @Test
    void testMultipleCodes() throws IOException {
        writer.writeCode("101");
        writer.writeCode("11");
        writer.writeCode("001");

        writer.finish();

        byte[] data = output.toByteArray();

        //10111001
        assertEquals(1, data.length);
        assertEquals(185, data[0] & 0xFF);
    }

    @Test
    void testMultipleBytes() throws IOException {
        writer.writeCode("1010101011110000");
        writer.finish();

        byte[] data = output.toByteArray();

        assertEquals(2, data.length);
        assertEquals(170, data[0] & 0xFF);
        assertEquals(240, data[1] & 0xFF);
    }

    @Test
    void testByteBoundary() throws IOException {
        writer.writeCode("1111111");
        writer.writeCode("01");

        writer.finish();

        byte[] data = output.toByteArray();

        //11111110 10000000
        assertEquals(2, data.length);
        assertEquals(254, data[0] & 0xFF);
        assertEquals(128, data[1] & 0xFF);
    }

    @Test
    void testLectureCodes() throws IOException {
        writer.writeCode("0");
        writer.writeCode("101");
        writer.writeCode("100");
        writer.writeCode("111");
        writer.writeCode("1101");
        writer.writeCode("1100");

        writer.finish();

        byte[] data = output.toByteArray();

        assertEquals(3, data.length);
        assertEquals(89, data[0] & 0xFF);
        assertEquals(247, data[1] & 0xFF);
        assertEquals(0, data[2] & 0xFF);
    }

    @Test
    void testInvalidBit() {
        assertThrows(IllegalArgumentException.class,
                () -> writer.writeBit(2));

        assertThrows(IllegalArgumentException.class,
                () -> writer.writeBit(-1));
    }

    @Test
    void testInvalidCode() {
        assertThrows(IllegalArgumentException.class,
                () -> writer.writeCode("101A01"));
    }

    @Test
    void testNullCode() {
        assertThrows(IllegalArgumentException.class,
                () -> writer.writeCode(null));
    }

    @Test
    void testFinishTwice() throws IOException {
        writer.writeCode("101");

        writer.finish();
        writer.finish();

        assertEquals(1, output.size());
    }

    @Test
    void testLargeCode() throws IOException {

        for (int i = 0; i < 100000; i++) {
            writer.writeBit(1);
        }

        writer.finish();

        byte[] data = output.toByteArray();

        assertEquals(12500, data.length);

        for (int i = 0; i < data.length; i++) {
            assertEquals(255, data[i] & 0xFF);
        }
    }
}