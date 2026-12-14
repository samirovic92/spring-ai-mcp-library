package com.example.library;

import java.util.List;

import io.modelcontextprotocol.spec.McpSchema.GetPromptResult;
import io.modelcontextprotocol.spec.McpSchema.PromptMessage;
import io.modelcontextprotocol.spec.McpSchema.Role;
import io.modelcontextprotocol.spec.McpSchema.TextContent;
import tools.jackson.databind.json.JsonMapper;

import org.springframework.ai.mcp.annotation.McpArg;
import org.springframework.ai.mcp.annotation.McpComplete;
import org.springframework.ai.mcp.annotation.McpPrompt;
import org.springframework.ai.mcp.annotation.McpResource;
import org.springframework.stereotype.Component;

@Component
public class LibraryResourcesAndPrompts {

	private final BookRepository repository;

	private final JsonMapper jsonMapper;

	public LibraryResourcesAndPrompts(BookRepository repository, JsonMapper jsonMapper) {
		this.repository = repository;
		this.jsonMapper = jsonMapper;
	}

	@McpResource(uri = "library://books/{isbn}", name = "Book", description = "A single book as JSON",
			mimeType = "application/json")
	public String book(String isbn) {
		Book book = repository.find(isbn).orElseThrow(() -> new IllegalArgumentException("Unknown ISBN: " + isbn));
		return jsonMapper.writeValueAsString(book);
	}

	@McpComplete(uri = "library://books/{isbn}")
	public List<String> completeIsbn(String prefix) {
		return repository.all().stream().map(Book::isbn).filter(i -> i.startsWith(prefix)).sorted().toList();
	}

	@McpPrompt(name = "recommend", description = "Ask for a reading recommendation on a topic")
	public GetPromptResult recommend(
			@McpArg(name = "topic", description = "Topic of interest", required = true) String topic) {
		String text = "Use the search_books tool to find books about '" + topic
				+ "' and recommend the best available one, explaining why.";
		return new GetPromptResult("Reading recommendation",
				List.of(new PromptMessage(Role.USER, new TextContent(text))));
	}

}
