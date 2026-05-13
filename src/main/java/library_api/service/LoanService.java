package library_api.service;

import jakarta.transaction.Transactional;
import library_api.dto.LoanRequest;
import library_api.dto.LoanResponse;
import library_api.exception.BookAlreadyLoanedException;
import library_api.exception.BookNotFoundException;
import library_api.model.Book;
import library_api.model.Loan;
import library_api.repository.BookRepository;
import library_api.repository.LoanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LoanService {

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;

    @Transactional
    public LoanResponse createLoan(LoanRequest request) {
        Book book = bookRepository.findById(request.getBookId())
                .orElseThrow(() -> new BookNotFoundException(request.getBookId()));

        boolean alreadyLoaned = loanRepository.findByBookAndReturnDateIsNull(book).isPresent();
        if (alreadyLoaned) {
            throw new BookAlreadyLoanedException(request.getBookId());
        }

        Loan loan = Loan.builder()
                .book(book)
                .loanDate(LocalDate.now())
                .build();

        Loan saved = loanRepository.save(loan);
        return mapToResponse(saved);
    }

    public List<LoanResponse> getAllLoans() {
        return loanRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private LoanResponse mapToResponse(Loan loan) {
        return LoanResponse.builder()
                .id(loan.getId())
                .bookId(loan.getBook().getId())
                .bookTitle(loan.getBook().getTitle())
                .loanDate(loan.getLoanDate())
                .returnDate(loan.getReturnDate())
                .build();
    }
}