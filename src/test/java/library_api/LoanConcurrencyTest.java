package library_api;

import library_api.dto.BookRequest;
import library_api.dto.BookResponse;
import library_api.dto.LoanRequest;
import library_api.repository.BookRepository;
import library_api.repository.LoanRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class LoanConcurrencyTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private LoanRepository loanRepository;

    @BeforeEach
    void setUp() {
        loanRepository.deleteAll();
        bookRepository.deleteAll();
    }

    @Test
    void onlyOneLoan_shouldBeCreated_whenMultipleThreadsRequestSameBook() throws InterruptedException {
        // Skapa en bok
        BookRequest bookRequest = new BookRequest();
        bookRequest.setTitle("Clean Code");
        bookRequest.setAuthor("Robert Martin");

        ResponseEntity<BookResponse> bookResponse = restTemplate.postForEntity(
                "/api/v1/books", bookRequest, BookResponse.class);

        Long bookId = bookResponse.getBody().getId();

        // 100 trådar försöker låna samma bok samtidigt
        int threadCount = 100;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                LoanRequest loanRequest = new LoanRequest();
                loanRequest.setBookId(bookId);

                ResponseEntity<String> response = restTemplate.postForEntity(
                        "/api/v1/loans", loanRequest, String.class);

                if (response.getStatusCode() == HttpStatus.CREATED) {
                    successCount.incrementAndGet();
                }
            });
        }

        executor.shutdown();
        executor.awaitTermination(30, TimeUnit.SECONDS);

        // Endast ett lån ska ha skapats
        assertThat(successCount.get()).isEqualTo(1);
        assertThat(loanRepository.count()).isEqualTo(1);
    }
}