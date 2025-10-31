# Tagger - Modernized for JDK 17+

A comprehensive rewrite of the TaggerJava6 audio metadata editor, modernized to use JDK 17+ features and contemporary coding practices.

## 🚀 What's New in the Modern Version

**Original**: TaggerJava6 is a tool for editing the metadata of m4a and m4v files.

**Modern**: Enhanced audio metadata editor with JDK 17+ features, improved error handling, async operations, and type safety.

### JDK 17+ Features Implemented

- **Records** for immutable data classes (`TaggerConfig`, `ExecutionResult`, `ApplicationError`)
- **Sealed Classes** for controlled inheritance and type safety
- **Pattern Matching** in switch expressions for cleaner code
- **Text Blocks** for multi-line string literals
- **var declarations** for type inference
- **Enhanced Collections** with `Map.of()`, `List.of()`, and Stream API
- **Optional** for null safety throughout the codebase
- **CompletableFuture** for asynchronous operations

### Modern Files Created
- `TaggerModern.java` - Main modernized application class with records and sealed classes
- `TabModern.java` - Enhanced tab implementation with modern UI patterns  
- `OpenActionModern.java` - Async file opening with CompletableFuture
- `AtomicParsleyModern.java` - Enhanced wrapper with better error handling
- `ErrorHandling.java` - Comprehensive error handling with sealed interfaces
- `module-info.java` - Module declaration for Java Platform Module System

### Build System
- Updated `pom.xml` with JDK 17+ configuration
- Maven profiles for development, production, and native compilation
- Support for GraalVM native image compilation

## Original TaggerJava6 Documentation
