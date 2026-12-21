package algorithm;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

public class FrequencyCounter {
    private long[] frequencies;
    private long totalBytes;
    private int uniqueBytes;

    public FrequencyCounter() {
        frequencies = new long[256];
        totalBytes = 0;
        uniqueBytes = 0;
    }

    private void reset() {
        for (int i = 0; i < frequencies.length; i++) {
            frequencies[i] = 0;
        }
        totalBytes=0;
        uniqueBytes=0;
    }

    // time: O(n), space: O(1)
    public void count(File file) throws IOException {
        if (file == null || !file.isFile())
            throw new IllegalArgumentException("invalid file");
        reset();

        try (BufferedInputStream input = new BufferedInputStream(new FileInputStream(file))) {

            byte[] buffer = new byte[8192];
            int bytesRead;

            while ((bytesRead = input.read(buffer)) != -1) {
                for (int i = 0; i < bytesRead; i++) {

                    int value = buffer[i] & 0xFF;

                    if (frequencies[value] == 0)
                        uniqueBytes++;

                    frequencies[value]++;
                }
                totalBytes += bytesRead;
            }
        }
    }

    public long[] getFrequencies() {
        return frequencies.clone();
    }
    public long getTotalBytes() {
        return totalBytes;
    }
    public int getUniqueBytes() {
        return uniqueBytes;
    }
}
