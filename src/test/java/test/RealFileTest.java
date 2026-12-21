package test;

import algorithm.HuffmanCompressor;
import algorithm.HuffmanDecompressor;
import model.CompressionResult;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

public class RealFileTest {

    @TempDir
    Path tempDir;

    @Test
    void testRealFiles() throws IOException {

        File folder = new File("samples");

        assumeTrue(folder.isDirectory(),
                "samples folder is missing");

        File[] files = folder.listFiles();

        assertNotNull(files);

        HuffmanCompressor compressor = new HuffmanCompressor();

        HuffmanDecompressor decompressor =
                new HuffmanDecompressor();

        int count = 0;

        for (int i = 0; i < files.length; i++) {

            File original = files[i];

            //skip directories
            if (!original.isFile())
                continue;

            Path testFolder = Files.createDirectory(
                    tempDir.resolve("case" + i));

            File compressed = testFolder.resolve(
                    "compressed.huff").toFile();

            File restored = testFolder.resolve(
                    "restored.bin").toFile();

            //compress
            CompressionResult result =
                    compressor.compress(original, compressed);

            //decompress
            decompressor.decompress(compressed, restored);

            //compare original and restored files
            long mismatch = Files.mismatch(
                    original.toPath(), restored.toPath());

            assertEquals(-1L, mismatch,
                    original.getName() +
                            " mismatch at byte " + mismatch);

            assertEquals(original.length(),
                    restored.length());

            assertEquals(compressed.length(),
                    result.getCompressedSize());

            count++;
        }

        assumeTrue(count > 0, "no sample files found");
    }
}