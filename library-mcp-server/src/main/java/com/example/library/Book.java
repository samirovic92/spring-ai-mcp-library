package com.example.library;

public record Book(String isbn, String title, String author, int year, boolean available) {

	public Book withAvailable(boolean available) {
		return new Book(isbn, title, author, year, available);
	}

}
