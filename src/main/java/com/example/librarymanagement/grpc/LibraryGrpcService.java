package com.example.librarymanagement.grpc;

import com.example.librarymanagement.Model.*;
import com.example.librarymanagement.Repositories.*;
import com.example.librarymanagement.service.LibService;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class LibraryGrpcService extends LibraryServiceGrpc.LibraryServiceImplBase {
    private LibService libService;

    @Autowired
    private BookRepo bookRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookRecordRepo bookRecordRepository;

    /**
     * Add a new book (Admin only)
     */
    @Override
    public void addBook(AddBookRequest request, StreamObserver<BookResponse> responseObserver) {
        try {
            ExpiryType expiryType = ExpiryType.fromString(request.getExpiryType());
            Book book = libService.addBook(
                    request.getTitle(),
                    request.getAuthor(),
                    expiryType,
                    request.getBorrowDurationHours()
            );

            BookResponse response = BookResponse.newBuilder()
                    .setId(book.getId())
                    .setTitle(book.getTitle())
                    .setAuthor(book.getAuthor())
                    .setAvailable(book.isAvailable())
                    .setExpiryType(book.getExpiryType().toString())
                    .setBorrowDurationHours(book.getBorrowDurationHours())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (IllegalArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("Invalid expiry type: " + request.getExpiryType())
                    .asException());
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                    .withDescription(e.getMessage())
                    .asException());
        }
    }

    /**
     * Get book details by ID
     */
    @Override
    public void getBook(GetBookRequest request, StreamObserver<BookResponse> responseObserver) {
        try {
            Book book = bookRepository.findById(request.getId())
                    .orElseThrow(() -> new RuntimeException("Book not found with id: " + request.getId()));

            BookResponse response = BookResponse.newBuilder()
                    .setId(book.getId())
                    .setTitle(book.getTitle())
                    .setAuthor(book.getAuthor())
                    .setAvailable(book.isAvailable())
                    .setExpiryType(book.getExpiryType().toString())
                    .setBorrowDurationHours(book.getBorrowDurationHours())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (RuntimeException e) {
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(e.getMessage())
                    .asException());
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                    .withDescription(e.getMessage())
                    .asException());
        }
    }

    /**
     * List all available books
     */
    @Override
    public void listAvailableBooks(Empty request, StreamObserver<BookListResponse> responseObserver) {
        try {
            List<Book> books = libService.listAvailableBooks();

            BookListResponse response = BookListResponse.newBuilder()
                    .addAllBooks(books.stream()
                            .map(this::convertBookToResponse)
                            .collect(Collectors.toList()))
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                    .withDescription(e.getMessage())
                    .asException());
        }
    }

    /**
     * Borrow a book
     */
    @Override
    public void borrowBook(BorrowBookRequest request, StreamObserver<BookRecordResponse> responseObserver) {
        try {
            BookRecord record = libService.borrowBook(request.getBookId());

            BookRecordResponse response = convertBookRecordToResponse(record);
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (RuntimeException e) {
            responseObserver.onError(Status.FAILED_PRECONDITION
                    .withDescription(e.getMessage())
                    .asException());
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                    .withDescription(e.getMessage())
                    .asException());
        }
    }

    /**
     * List borrowed books by current user
     */
    @Override
    public void listBorrowedBooks(Empty request, StreamObserver<BookRecordListResponse> responseObserver) {
        try {
            List<BookRecord> records = libService.listBorrowedBooks();

            BookRecordListResponse response = BookRecordListResponse.newBuilder()
                    .addAllRecords(records.stream()
                            .map(this::convertBookRecordToResponse)
                            .collect(Collectors.toList()))
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                    .withDescription(e.getMessage())
                    .asException());
        }
    }

    /**
     * Return a borrowed book
     */
    @Override
    public void returnBook(ReturnBookRequest request, StreamObserver<ReturnBookResponse> responseObserver) {
        try {
            libService.returnBook(request.getRecordId());

            ReturnBookResponse response = ReturnBookResponse.newBuilder()
                    .setSuccess(true)
                    .setMessage("Book returned successfully")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (RuntimeException e) {
            responseObserver.onError(Status.FAILED_PRECONDITION
                    .withDescription(e.getMessage())
                    .asException());
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                    .withDescription(e.getMessage())
                    .asException());
        }
    }

    /**
     * User signup
     */
    @Override
    public void signup(SignupRequest request, StreamObserver<UserResponse> responseObserver) {
        try {
            Role role = Role.fromString(request.getRole());
            User user = libService.signup(request.getUsername(), request.getPassword(), role);

            UserResponse response = UserResponse.newBuilder()
                    .setId(user.getId())
                    .setUsername(user.getUsername())
                    .setRole(user.getRole().toString())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (IllegalArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("Invalid role: " + request.getRole())
                    .asException());
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                    .withDescription(e.getMessage())
                    .asException());
        }
    }

    // Helper methods
    private BookResponse convertBookToResponse(Book book) {
        return BookResponse.newBuilder()
                .setId(book.getId())
                .setTitle(book.getTitle())
                .setAuthor(book.getAuthor())
                .setAvailable(book.isAvailable())
                .setExpiryType(book.getExpiryType().toString())
                .setBorrowDurationHours(book.getBorrowDurationHours())
                .build();
    }

    private BookRecordResponse convertBookRecordToResponse(BookRecord record) {
        return BookRecordResponse.newBuilder()
                .setId(record.getId())
                .setUserId(record.getUser().getId())
                .setBookId(record.getBook().getId())
                .setTitle(record.getBook().getTitle())
                .setAuthor(record.getBook().getAuthor())
                .setBorrowTime(record.getBorrowTime() != null ? record.getBorrowTime().toString() : "")
                .setExpiryTime(record.getExpiryTime() != null ? record.getExpiryTime().toString() : "")
                .setReturnTime(record.getReturnTime() != null ? record.getReturnTime().toString() : "")
                .build();
    }
}