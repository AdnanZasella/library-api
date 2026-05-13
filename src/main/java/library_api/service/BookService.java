package library_api.service;

import library_api.dto.BookListResponseV2;
import library_api.dto.BookRequest;
import library_api.dto.BookResponse;
import library_api.dto.BookResponseV2;
import library_api.exception.BookNotFoundException;
import library_api.model.Book;
import library_api.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;

    public BookResponse createBook(BookRequest request) {
        Book book = Book.builder()
                .title(request.getTitle())
                .authorName(request.getAuthor())
                .isbn(request.getIsbn())
                .publishedYear(request.getPublishedYear())
                .build();

        Book saved = bookRepository.save(book);
        return mapToResponse(saved);
    }

    public List<BookResponse> getAllBooks() {
        return bookRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public BookResponse getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
        return mapToResponse(book);
    }

    private BookResponse mapToResponse(Book book) {
        return BookResponse.builder()
                .id(book.getId())
                .title(book.getTitle())
                .author(book.getAuthorName())
                .isbn(book.getIsbn())
                .publishedYear(book.getPublishedYear())
                .build();
    }

    public BookListResponseV2 getAllBooksV2() {
        List<BookResponseV2> books = bookRepository.findAll()
                .stream()
                .map(this::mapToResponseV2)
                .collect(Collectors.toList());

        return new BookListResponseV2(books, "v2");
    }

    private BookResponseV2 mapToResponseV2(Book book) {
        return BookResponseV2.builder()
                .id(book.getId())
                .title(book.getTitle())
                .author(book.getAuthorName())
                .isbn(book.getIsbn())
                .publishedYear(book.getPublishedYear())
                .available(true)
                .build();
    }
}