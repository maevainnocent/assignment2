# Question 2 – Answers

## Part C – Design Explanation and Justification

### Design Patterns Used and How They Are Demonstrated

**1. Factory Method (document creation)**

| Factory Method role | Implementation |
|---|---|
| Product | `Document` interface, which declares `String generate()` |
| Concrete products | `PdfDocument`, `WordDocument`, `TextDocument` |
| Creator | abstract class `DocumentGenerator`, which declares the factory method `protected abstract Document createDocument()` |
| Concrete creators | `PdfDocumentGenerator`, `WordDocumentGenerator`, `TextDocumentGenerator` |

`DocumentGenerator.generate()` contains the workflow all generators share. It calls the factory method `createDocument()`, asks the returned `Document` to `generate()`, and records the document in the registry. Each subclass overrides only `createDocument()` to decide which concrete `Document` to make. Through polymorphism, `generate()` works with any `Document` without knowing its concrete type. That removes the original `if/else if` chain on the `type` string.

**2. Singleton (shared registry)**

`DocumentRegistry` has:
* a `private` constructor, so application code cannot write `new DocumentRegistry()`
* a `private static final DocumentRegistry INSTANCE`, which is created eagerly
* a `public static DocumentRegistry getInstance()` method that always returns that one instance

The class is also declared `final`, so no one can subclass it to create more instances. `recordDocument()` and `getDocumentCount()` are `synchronized`, so the count stays correct if several threads generate documents at once.

### Justification of Design Choices

* **Separating creation from use.** In the original, `DocumentGenerator` both decided which document to create and used it. Factory Method moves the "which document" decision into the concrete creator subclasses. The shared code in `DocumentGenerator.generate()` depends only on the `Document` abstraction.
* **Open/Closed Principle.** A new format only needs a new `Document` class and a new `DocumentGenerator` subclass. No existing creator, product, or the `generate()` method changes.
* **No type conditionals.** Choosing the format now means choosing a generator class instead of passing a string. The `"Unsupported document type"` case can no longer happen, because an unsupported type is simply a class that does not exist.
* **Correct application-wide count.** The bug in the original came from each `DocumentGenerator` creating its own registry with `new DocumentRegistry()`. Singleton makes it impossible to create a second registry, so every generator reports the same total. With the original client sequence, both generators now report `3`.
* **Counting exactly once, only on success.** `generate()` calls `recordDocument()` only after `createDocument().generate()` returns. If creation or generation throws, the count is not incremented. Because the counting is in the base class, it happens exactly once per generation and a subclass cannot forget it.
* **Eager initialization.** It is the simplest thread-safe Singleton. The registry is small, so creating it up front costs nothing.

### How the Patterns Work Together

Factory Method handles **what** gets created, and Singleton handles **where** the results are counted. The Template-style `generate()` method in the abstract creator is where they meet. Every concrete creator inherits `generate()`, and `generate()` always records into `DocumentRegistry.getInstance()`. So however many generator objects or subclasses exist, all of them feed one shared registry. `getDocumentCount()` on any generator delegates to that same instance.

## Part D – Requirements Evolution (HTML and CSV)

**Classes to add:**

1. `HtmlDocument implements Document`, whose `generate()` returns `"Generating HTML document"`.
2. `CsvDocument implements Document`, whose `generate()` returns `"Generating CSV document"`.
3. `HtmlDocumentGenerator extends DocumentGenerator`, which overrides `createDocument()` to return `new HtmlDocument()`.
4. `CsvDocumentGenerator extends DocumentGenerator`, which overrides `createDocument()` to return `new CsvDocument()`.

**Classes and methods that stay unchanged:**

* the `Document` interface
* `DocumentGenerator`, including `generate()` and `getDocumentCount()`
* `PdfDocument`, `WordDocument`, `TextDocument` and their generators
* `DocumentRegistry`

The new generators automatically share the registry. They inherit `generate()`, which records into `DocumentRegistry.getInstance()`, so registry sharing needs no extra work. Only client code that wants HTML or CSV documents would instantiate the new generator classes. I would also add JUnit tests that check the two new messages and confirm that HTML and CSV generations increase the shared count.
