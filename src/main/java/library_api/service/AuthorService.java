package library_api.service;

import library_api.dto.AuthorRequest;
import library_api.dto.AuthorResponse;
import library_api.dto.BookResponse;
import library_api.exception.AuthorNotFoundException;
import library_api.model.Author;
import library_api.repository.AuthorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthorService {

    private final AuthorRepository authorRepository;

    public AuthorResponse createAuthor(AuthorRequest request) {
        Author author = Author.builder()
                .name(request.getName())
                .build();

        Author saved = authorRepository.save(author);
        return mapToResponse(saved);
    }

    public AuthorResponse getAuthorById(Long id) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new AuthorNotFoundException(id));
        return mapToResponse(author);
    }

    public List<BookResponse> getBooksByAuthor(Long id) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new AuthorNotFoundException(id));

        return author.getBooks()
                .stream()
                .map(book -> BookResponse.builder()
                        .id(book.getId())
                        .title(book.getTitle())
                        .author(book.getAuthorName())
                        .isbn(book.getIsbn())
                        .publishedYear(book.getPublishedYear())
                        .build())
                .collect(Collectors.toList());
    }

    private AuthorResponse mapToResponse(Author author) {
        return AuthorResponse.builder()
                .id(author.getId())
                .name(author.getName())
                .books(author.getBooks() == null ? List.of() :
                        author.getBooks().stream()
                                .map(book -> BookResponse.builder()
                                        .id(book.getId())
                                        .title(book.getTitle())
                                        .author(book.getAuthorName())
                                        .isbn(book.getIsbn())
                                        .publishedYear(book.getPublishedYear())
                                        .build())
                                .collect(Collectors.toList()))
                .build();
    }
}
