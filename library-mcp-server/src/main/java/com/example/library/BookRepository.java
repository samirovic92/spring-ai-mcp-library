package com.example.library;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Repository;

@Repository
public class BookRepository {

	private final Map<String, Book> books = new ConcurrentHashMap<>();

	public BookRepository() {
		save(new Book("978-0134685991", "Effective Java", "Joshua Bloch", 2018, true));
		save(new Book("978-1617294945", "Spring in Action", "Craig Walls", 2018, true));
		save(new Book("978-0132350884", "Clean Code", "Robert C. Martin", 2008, true));
	}

	public Book save(Book book) {
		books.put(book.isbn(), book);
		return book;
	}

	public Optional<Book> find(String isbn) {
		return Optional.ofNullable(books.get(isbn));
	}

	public Collection<Book> all() {
		return books.values();
	}

}
