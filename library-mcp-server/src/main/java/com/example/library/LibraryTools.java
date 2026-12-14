package com.example.library;

import java.util.List;
import java.util.Locale;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;
import org.springframework.stereotype.Component;

/**
 * MCP tools. A RuntimeException thrown here becomes an error result that the LLM sees.
 */
@Component
public class LibraryTools {

	private final BookRepository repository;

	public LibraryTools(BookRepository repository) {
		this.repository = repository;
	}

	@McpTool(name = "search_books", description = "Search books by text in the title or the author",
			annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false))
	public List<Book> searchBooks(
			@McpToolParam(description = "Text to search in title or author", required = true) String query) {
		String q = query.toLowerCase(Locale.ROOT);
		return repository.all()
			.stream()
			.filter(b -> b.title().toLowerCase(Locale.ROOT).contains(q)
					|| b.author().toLowerCase(Locale.ROOT).contains(q))
			.toList();
	}

	@McpTool(name = "borrow_book", description = "Borrow an available book by ISBN")
	public Book borrowBook(McpSyncRequestContext ctx,
			@McpToolParam(description = "ISBN of the book to borrow", required = true) String isbn) {
		ctx.info("Borrow request for " + isbn);
		Book book = findOrThrow(isbn);
		if (!book.available()) {
			throw new IllegalStateException("Book already borrowed: " + isbn);
		}
		return repository.save(book.withAvailable(false));
	}

	@McpTool(name = "return_book", description = "Return a borrowed book by ISBN")
	public Book returnBook(@McpToolParam(description = "ISBN of the book to return", required = true) String isbn) {
		return repository.save(findOrThrow(isbn).withAvailable(true));
	}

	@McpTool(name = "add_book", description = "Add a new book to the library")
	public Book addBook(@McpToolParam(description = "ISBN", required = true) String isbn,
			@McpToolParam(description = "Title", required = true) String title,
			@McpToolParam(description = "Author", required = true) String author,
			@McpToolParam(description = "Publication year", required = true) int year) {
		return repository.save(new Book(isbn, title, author, year, true));
	}

	private Book findOrThrow(String isbn) {
		return repository.find(isbn).orElseThrow(() -> new IllegalArgumentException("Unknown ISBN: " + isbn));
	}

}
