package com.example.librarymanagement.controllers;

import com.example.librarymanagement.Model.*;
import com.example.librarymanagement.exceptions.BookNotExist;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.librarymanagement.service.LibService;

import java.util.List;

@RestController
@RequestMapping("/api")
public class controller {

    @Autowired
    private LibService libService;

    // Signup
    @PostMapping("/auth/signup")
    public ResponseEntity<User> signup(@RequestParam String username, @RequestParam String password, @RequestParam String role) {
        Role userRole = Role.valueOf(role.toUpperCase());
        User user = libService.signup(username, password, userRole);
        return ResponseEntity.ok(user);
    }

    // Admin: Add book
    @PostMapping("/admin/books")
    public ResponseEntity<Book> addBook(@RequestParam String title, @RequestParam String author,
                                        @RequestParam String expiryType, @RequestParam(defaultValue = "0") int borrowDurationHours) {
        ExpiryType type = ExpiryType.valueOf(expiryType.toUpperCase());
        Book book = libService.addBook(title, author, type, borrowDurationHours);
        return ResponseEntity.ok(book);
    }

    // User: List available books
    @GetMapping("/user/books/available")
    public ResponseEntity<List<Book>> listAvailableBooks() {
        return ResponseEntity.ok(libService.listAvailableBooks());
    }

    // User: Borrow book
    @PostMapping("/user/borrow/{bookId}")
    public ResponseEntity<BookRecord> borrowBook(@PathVariable Long bookId) {
        return ResponseEntity.ok(libService.borrowBook(bookId));
    }

    // User: List borrowed
    @GetMapping("/user/borrowed")
    public ResponseEntity<List<BookRecord>> listBorrowed() {
        return ResponseEntity.ok(libService.listBorrowedBooks());
    }

    // User: Return book
    @PostMapping("/user/return/{recordId}")
    public ResponseEntity<String> returnBook(@PathVariable Long recordId) {
        libService.returnBook(recordId);
        return ResponseEntity.ok("Book returned");
    }

    @DeleteMapping("/user/delete/{OutdatedBookIDFromLibrary}")
    public ResponseEntity<Long> removeBook(@PathVariable Long bookID) throws BookNotExist {
        return ResponseEntity.ok(bookID);
    }
}
