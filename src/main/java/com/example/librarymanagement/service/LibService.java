package com.example.librarymanagement.service;

import com.example.librarymanagement.Repositories.BookRecordRepo;
import com.example.librarymanagement.Repositories.BookRepo;
import com.example.librarymanagement.Repositories.UserRepository;
import com.example.librarymanagement.Model.*;
import com.example.librarymanagement.exceptions.BookNotExist;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class LibService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookRepo bookRepository;

    @Autowired
    private BookRecordRepo borrowRecordRepository;

    public User signup(String username, String password, Role role) {
        User user = User.builder()
                .username(username)
                .password(password)
                .role(role).build();
        return userRepository.save(user);
    }

    // Admin adds book
    public Book addBook(String title, String author, ExpiryType expiryType, int borrowDurationHours) {
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        book.setExpiryType(expiryType);
        book.setBorrowDurationHours(borrowDurationHours);
        return bookRepository.save(book);
    }

    // User borrows book
    public BookRecord borrowBook(Long bookId) {
        User user = getCurrentUser();
        Book book = bookRepository.findById(bookId).orElseThrow();
        if (!book.isAvailable()) {
            throw new RuntimeException("Book not available");
        }
        book.setAvailable(false);
        bookRepository.save(book);

        BookRecord record = new BookRecord();
        record.setUser(user);
        record.setBook(book);
        record.setBorrowTime(LocalDateTime.now());

        if (book.getExpiryType() == ExpiryType.TIMED) {
            record.setExpiryTime(LocalDateTime.now().plusHours(book.getBorrowDurationHours()));
        } else if (book.getExpiryType() == ExpiryType.DAILY) {
            LocalDateTime today10pm = LocalDateTime.now().with(LocalTime.of(22, 0));
            if (LocalDateTime.now().isAfter(today10pm)) {
                today10pm = today10pm.plusDays(1);
            }
            record.setExpiryTime(today10pm);
        }

        return borrowRecordRepository.save(record);
    }

    // List borrowed books
    public List<BookRecord> listBorrowedBooks() {
        User user = getCurrentUser();
        // Check for expiries first
        checkExpiries();
        return borrowRecordRepository.findByUserAndReturnTimeIsNull(user);
    }

    // Return book
    public void returnBook(Long recordId){
        User user = getCurrentUser();
        BookRecord record = borrowRecordRepository.findById(recordId).orElseThrow();
        if (!record.getUser().equals(user) || record.getReturnTime() != null) {
            throw new RuntimeException("Invalid return");
        }
        record.setReturnTime(LocalDateTime.now());
        borrowRecordRepository.save(record);
        Book book = record.getBook();
        book.setAvailable(true);
        bookRepository.save(book);
    }

    // Scheduled task to check expiries (every minute)
    @Scheduled(fixedRate = 60000)
    public void checkExpiries() {
        List<BookRecord> activeBorrows = borrowRecordRepository.findByReturnTimeIsNull();
        LocalDateTime now = LocalDateTime.now();
        for (BookRecord record : activeBorrows) {
            if (record.getExpiryTime() != null && now.isAfter(record.getExpiryTime())) {
                record.setReturnTime(now);
                borrowRecordRepository.save(record);
                Book book = record.getBook();
                book.setAvailable(true);
                bookRepository.save(book);
            } else if (record.getBook().getExpiryType() == ExpiryType.DAILY) {
                // For daily, expiry is set to 10pm, so handled above
            }
        }
    }

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username);
    }

    // List available books (for users)
    public List<Book> listAvailableBooks() {
        checkExpiries(); // Ensure up-to-date
        return bookRepository.findByAvailableTrue();
    }

    public void removeBook(Long bookID) throws BookNotExist {
        if(bookRepository.existsById(bookID)){
            bookRepository.existsById(bookID);
        }
        else {
            throw new BookNotExist("Library books are already updated ");
        }
    }
}
