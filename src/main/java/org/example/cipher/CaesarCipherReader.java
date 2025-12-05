package org.example.cipher;

import java.io.FilterReader;
import java.io.IOException;
import java.io.Reader;

public class CaesarCipherReader extends FilterReader {

    private final int shiftKey;

    public CaesarCipherReader(Reader in, char key) {
        super(in);
        this.shiftKey = (int) key;
    }

    @Override
    public int read() throws IOException {
        int c = super.read();
        if (c == -1) {
            return -1;
        }
        return c - shiftKey;
    }

    @Override
    public int read(char[] cbuf, int off, int len) throws IOException {
        int charsRead = super.read(cbuf, off, len);
        if (charsRead == -1) {
            return -1;
        }
        for (int i = 0; i < charsRead; i++) {
            cbuf[off + i] = (char) (cbuf[off + i] - shiftKey);
        }
        return charsRead;
    }
}
