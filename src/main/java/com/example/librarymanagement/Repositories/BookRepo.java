package com.example.librarymanagement.Repositories;

import com.example.librarymanagement.Model.Book;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookRepo extends JpaRepository<Book,Long> {
    List<Book> findByAvailableTrue();
}
