package com.phenikaa.library;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class LibraryApplication {
    public static void main(String[] args) {
        SpringApplication.run(LibraryApplication.class, args);
        System.out.println("\n✅  Thư viện Phenikaa đang chạy!");
        System.out.println("   Web:      http://localhost:8080");
        System.out.println("   API:      http://localhost:8080/api/books");
        System.out.println("   Database: http://localhost:8080/h2-console\n");
    }
}
