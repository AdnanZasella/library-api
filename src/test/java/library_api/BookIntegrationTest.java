package library_api;

import library_api.dto.*;
import library_api.repository.AuthorRepository;
import library_api.repository.LoanRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import library_api.repository.BookRepository;


import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class BookIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private AuthorRepository authorRepository;

    @BeforeEach
    void setUp() {
        loanRepository.deleteAll();
        bookRepository.deleteAll();
        authorRepository.deleteAll();
    }

    @Test
    void createBook_shouldReturn201() {
        BookRequest request = new BookRequest();
        request.setTitle("Clean Code");
        request.setAuthor("Robert Martin");
        request.setIsbn("123456");
        request.setPublishedYear(2008);

        ResponseEntity<BookResponse> response = restTemplate.postForEntity(
                "/api/v1/books", request, BookResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getTitle()).isEqualTo("Clean Code");
        assertThat(response.getBody().getAuthor()).isEqualTo("Robert Martin");
    }

    @Test
    void getBookById_shouldReturn200() {
        BookRequest request = new BookRequest();
        request.setTitle("Clean Code");
        request.setAuthor("Robert Martin");
        request.setIsbn("123456");
        request.setPublishedYear(2008);

        ResponseEntity<BookResponse> created = restTemplate.postForEntity(
                "/api/v1/books", request, BookResponse.class);

        Long id = created.getBody().getId();

        ResponseEntity<BookResponse> response = restTemplate.getForEntity(
                "/api/v1/books/" + id, BookResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getTitle()).isEqualTo("Clean Code");
    }

    @Test
    void getBookById_shouldReturn404_whenNotFound() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/v1/books/999", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void createLoan_shouldReturn201() {
        BookRequest bookRequest = new BookRequest();
        bookRequest.setTitle("Clean Code");
        bookRequest.setAuthor("Robert Martin");

        ResponseEntity<BookResponse> bookResponse = restTemplate.postForEntity(
                "/api/v1/books", bookRequest, BookResponse.class);

        LoanRequest loanRequest = new LoanRequest();
        loanRequest.setBookId(bookResponse.getBody().getId());

        ResponseEntity<LoanResponse> response = restTemplate.postForEntity(
                "/api/v1/loans", loanRequest, LoanResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody().getBookTitle()).isEqualTo("Clean Code");
    }

    @Test
    void createLoan_shouldReturn400_whenBookAlreadyLoaned() {
        BookRequest bookRequest = new BookRequest();
        bookRequest.setTitle("Clean Code");
        bookRequest.setAuthor("Robert Martin");

        ResponseEntity<BookResponse> bookResponse = restTemplate.postForEntity(
                "/api/v1/books", bookRequest, BookResponse.class);

        LoanRequest loanRequest = new LoanRequest();
        loanRequest.setBookId(bookResponse.getBody().getId());

        restTemplate.postForEntity("/api/v1/loans", loanRequest, LoanResponse.class);

        ResponseEntity<String> secondLoan = restTemplate.postForEntity(
                "/api/v1/loans", loanRequest, String.class);

        assertThat(secondLoan.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void createAuthor_andBook_shouldReturn201() {
        // Skapa author
        AuthorRequest authorRequest = new AuthorRequest();
        authorRequest.setName("Robert Martin");

        ResponseEntity<AuthorResponse> authorResponse = restTemplate.postForEntity(
                "/api/v1/authors", authorRequest, AuthorResponse.class);

        assertThat(authorResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(authorResponse.getBody().getName()).isEqualTo("Robert Martin");

        // Skapa bok
        BookRequest bookRequest = new BookRequest();
        bookRequest.setTitle("Clean Code");
        bookRequest.setAuthor("Robert Martin");

        ResponseEntity<BookResponse> bookResponse = restTemplate.postForEntity(
                "/api/v1/books", bookRequest, BookResponse.class);

        assertThat(bookResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(bookResponse.getBody().getTitle()).isEqualTo("Clean Code");
    }
}
