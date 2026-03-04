/*
 * Copyright © 2026 OSV
 *
 * Licensed under the MIT License;
 */
package com.osv.utils.offheap;

import java.lang.foreign.*;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * High-performance Buffer using FFM API (off-heap memory).
 * Lock-free, wait-free design with volatile counter.
 * Multiple producers and consumers compete safely using CAS operations.
 */
public final class HeapOffBuffer implements AutoCloseable {
    private static final Logger logger = LogManager.getLogger(HeapOffBuffer.class);
    public final AtomicBoolean isAccess = new AtomicBoolean(true);

    private final Arena arena;
    private final MemorySegment buffer;
    private volatile int toRead = 0;

    public HeapOffBuffer(int capacity,
                         ModeBuffer modeBuffer) {
        arena = switch (modeBuffer) {
            case ModeBuffer.SHARED -> Arena.ofShared();
            case ModeBuffer.CONFINED -> Arena.ofConfined();
            case ModeBuffer.GLOBAL -> Arena.global();
            default -> Arena.ofAuto();
        };
        buffer = arena.allocate(AddressLayout.JAVA_BYTE, capacity);
        logger.debug("HeapOffBuffer initialized: capacity=[{}]; mode=[{}]", capacity, modeBuffer.toString());
    }

    public HeapOffBuffer() {
        BufferConfig config = BufferConfig.fromResource("BufferConfig.yml");
        Objects.requireNonNull(config, "Config cannot be null");
        int size = config.capacity();
        ModeBuffer mb = config.modeBuffer();
        if (mb == ModeBuffer.SHARED) {
            this.arena = Arena.ofShared();
        } else {
            this.arena = Arena.ofConfined();
        }
        buffer = arena.allocate(AddressLayout.JAVA_BYTE, size);
        logger.debug("HeapOffBuffer initialized: capacity=[{}]; mode=[{}]", size, mb.toString());
    }

    /**
     * Writes the given byte array to this instance's native memory segment.
     *
     * @param src the bytes to write; must not be {@code null}
     * @return {@code true} if all bytes were written successfully, {@code false} otherwise
     */
    public boolean write(byte[] src) {
        if (isAccess.compareAndSet(true, false)) {
            try {
                buffer.copyFrom(MemorySegment.ofArray(src));
                toRead = src.length;
            } catch (IndexOutOfBoundsException e) {
                logger.error("Error writing into offHeap: [{}]", e.getMessage());
                return false;
            } finally {
                isAccess.compareAndSet(false, true);
            }
        } else {
            Thread.onSpinWait();
            return false;
        }
        return true;
    }


    /**
     * Reads the bytes from the most recent {@link #write(byte[])} call into the given array.
     * Fails with {@code -1} if {@code dest.length} is less than the size of the last write.
     *
     * @param dest the buffer to receive the data; must be at least as large as the last written payload
     * @return number of bytes read (always equal to the prior write size on success), or {@code -1}
     */
    public int read(byte[] dest) {
        if (dest.length < toRead) {
            return -1;
        }
        if (isAccess.getAcquire()) {
            buffer.asByteBuffer().get(dest, 0, toRead);
            return toRead;
        }
        return 0;
    }

    public void close() {
        try {
            if (arena != null && arena.scope().isAlive()) {
                arena.close();
                logger.info("RingBuffer closed successfully");
            }
        } catch (Exception e) {
            logger.error("Error closing RingBuffer arena: {}", e.getMessage());
        }
    }

}
