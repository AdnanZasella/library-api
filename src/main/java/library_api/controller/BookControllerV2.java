package library_api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import library_api.dto.BookListResponseV2;
import library_api.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v2/books")
@RequiredArgsConstructor
@Tag(name = "Books V2", description = "Library API version 2")
public class BookControllerV2 {

    private final BookService bookService;

    @GetMapping
    @Operation(summary = "Get all books with availability")
    @ApiResponse(responseCode = "200", description = "List of books with availability")
    public BookListResponseV2 getAllBooks() {
        return bookService.getAllBooksV2();
    }
}
