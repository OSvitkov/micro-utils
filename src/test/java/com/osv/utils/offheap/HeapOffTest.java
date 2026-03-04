package com.osv.utils.offheap;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class HeapOffTest {
    private final HeapOffBuffer offHeap = new HeapOffBuffer(64, ModeBuffer.SHARED);
    private final HeapOffBuffer offHeapConf = new HeapOffBuffer();

    @Test
    void testWriteRead() {
        byte[] records = new byte[64];
        String str = "data-to-test:" + Thread.currentThread().threadId();

        assertTrue(offHeap.write("records".getBytes()));
        assertEquals(7, offHeap.read(records));
        assertEquals("records", new String(records, 0, offHeap.read(records)));

        assertTrue(offHeapConf.write(str.getBytes()));
        assertEquals(str, new String(records, 0, offHeapConf.read(records)));
    }
}