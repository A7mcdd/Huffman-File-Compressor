package model;

import file.FileHeader;

import java.io.File;

public class CompressionResult {

    private final FileHeader header;
    private final long[] frequencies;
    private final String[] codes;
    private final File outputFile;
    private final long compressedSize;
    private final long processingTime;

    public CompressionResult(FileHeader header, long[] frequencies,String[] codes, File outputFile,long compressedSize, long processingTime) {
        this.header = header;
        this.frequencies = frequencies.clone();
        this.codes = codes.clone();
        this.outputFile = outputFile;
        this.compressedSize = compressedSize;
        this.processingTime = processingTime;
    }

    //original size / compressed size
    public double getCompressionRatio() {
        if (compressedSize == 0)
            return 0;
        return (double) getOriginalSize() / compressedSize;
    }

    //percentage of saved space
    public double getSpaceSaving() {
        if (getOriginalSize() == 0)
            return 0;
        return (double) getSavedBytes() / getOriginalSize() * 100;
    }

    public long getSavedBytes() {
        return getOriginalSize() - compressedSize;
    }

    //compressed data without header
    public long getDataSize() {
        return compressedSize - getHeaderSize();
    }

    //convert ns to ms
    public double getProcessingTimeMs() {
        return processingTime / 1_000_000.0;
    }

    public long getOriginalSize() {
        return header.getOriginalSize();
    }

    public long getHeaderSize() {
        return header.getHeaderSize();
    }

    public HuffmanNode getRoot() {
        return header.getRoot();
    }

    public int getUniqueBytes() {
        return header.getUniqueBytes();
    }

    public FileHeader getHeader() {
        return header;
    }

    public long[] getFrequencies() {
        return frequencies.clone();
    }

    public String[] getCodes() {
        return codes.clone();
    }

    public File getOutputFile() {
        return outputFile;
    }

    public long getCompressedSize() {
        return compressedSize;
    }

    public long getProcessingTime() {
        return processingTime;
    }
}