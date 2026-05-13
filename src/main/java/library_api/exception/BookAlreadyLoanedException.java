package library_api.exception;

public class BookAlreadyLoanedException extends RuntimeException {

    public BookAlreadyLoanedException(Long id) {
        super("Book with id " + id + " is already loaned");
    }
}
