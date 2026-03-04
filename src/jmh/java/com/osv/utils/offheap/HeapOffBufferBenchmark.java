package com.osv.utils.offheap;

import org.openjdk.jmh.annotations.*;

@BenchmarkMode(Mode.Throughput)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 3, time = 5)
@Fork(value = 2, jvmArgsAppend = {
        "--enable-native-access=ALL-UNNAMED",
        "--sun-misc-unsafe-memory-access=allow",
})
@State(Scope.Benchmark)
@Threads(2)
public class HeapOffBufferBenchmark {
    @Param({"1024", "8192"})
    private int capacity;
    @Param({"SHARED", "CONFINED"})
    private ModeBuffer mode;
    private HeapOffBuffer heapOffBuffer;
    private byte[] data;

    @Setup(Level.Trial)
    public void setup() {
        data = new byte[capacity];
        heapOffBuffer = new HeapOffBuffer(capacity, mode);
    }

    @Benchmark
    public void write() {
        heapOffBuffer.write(("benchmark-data-to-test:" + Thread.currentThread().threadId()).getBytes());
    }

    @Benchmark
    public int read() {
        return heapOffBuffer.read(data);
    }
}
