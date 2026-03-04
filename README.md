# High-Speed Buffer

🚀 High-performance native memory buffer using **Java FFM API**, **Arena**, and **MemorySegment** for maximum off-heap data access speed.

## ✨ Features

- ✅ Java 25 + Foreign Function \& Memory (FFM) API
- ✅ Gradle 9.2.1 (Groovy DSL)
- ✅ Native memory via `Arena.ofConfined()` / `Arena.global()`
- ✅ Zero-copy data operations
- ✅ Multithreading compatibility


## 🛠 Requirements

```makefile
Java 25+
Gradle 9.2.1+
Intel/AMD x64
Linux/macOS/Windows
```


## 📦 Quick Start

```bash
git clone https://github.com/OSvitkov/micro-utils.git
cd micro-utils
gradle jmh
```


## 🔧 Usage

### Basic Example

```java
	HeapOffBuffer offHeap = new HeapOffBuffer(64, ModeBuffer.SHARED);
        HeapOffBuffer offHeapConf = new HeapOffBuffer();  // BufferConfig.yml

        byte[] toDST = new byte[64];
        String str = "data-to-test:" + Thread.currentThread().threadId();
        
	offHeap.write("records".getBytes());
        offHeap.read(toDST);

        offHeapConf.write(str.getBytes());
	offHeapConf.read(toDST)

```


## ⚡ Use Cases

**Perfect for:**

- Large data stream processing (video, audio, logs)
- Off-heap data caching
- Zero-copy data transfer between JVM and native code


*Full results: [results.txt](results.txt)*

```

## 🏗 Build \& Run

```bash
# Build
gradle build

# JMH Benchmarks
gradle jmh

# Tests
gradle test

# Clean
gradle clean
```


## 🔮 Roadmap

- [ ] Off-heap JSON/ProtoBuf serialization

## 📄 License

[MIT License](LICENSE) © 2026

***
