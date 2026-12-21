# HUFF

A single-file Huffman compressor for Java 21 and JavaFX 21. All processing is local.

## Run

Open this folder as a Maven project in IntelliJ. Select a full JDK 21 for the project and Maven runner, reload Maven and run gui.Launcher. Alternatively run the following commands in PowerShell from this folder. The first Maven run needs internet access.

    .\mvnw.cmd clean test
    .\mvnw.cmd javafx:run

## Demo

1. Drop samples/lecture.txt onto Dashboard. The file has the six symbol frequencies from the lecture. Choose Compress file.
2. Expect 100 bytes of input, a 28-byte header and 28 bytes of packed data. The 56-byte archive saves 44% including the header.
3. Open Encoding table, then Huffman tree. Select F to trace 1100. Use Fit for an overview, zoom and drag to inspect branches. Open Header inspector for raw bytes and the code table.
4. Drop the new .huff file on Dashboard. Review the proposed name, then choose Decompress file. HUFF uses a fresh output path and preserves existing files.

![Dashboard](preview/dashboard.png)
![Tree](preview/tree.png)

## Format and limits

Version 1 stores HUFF, version, original size, UTF-8 extension length and bytes, distinct byte count, then a byte-aligned preorder tree and packed payload. Internal nodes use 0 and leaves use 1 followed by eight bits. The original base name is inferred from the archive name. The file format has no checksum. JUnit integration tests compare restored files byte by byte.

The progress indicator shows activity. Decompression time excludes the extra frequency-counting pass for the analysis views. The app processes one file at a time. Avoid editing a file while it is being read.
