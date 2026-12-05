package com.library.loan.client;

import com.library.loan.model.Book;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

/** Communication synchrone (HTTP/REST via OpenFeign + Eureka) avec book-service. */
@FeignClient(name = "BOOK-SERVICE")
public interface BookRestClient {

    @GetMapping("/api/books/{id}")
    Book getBook(@PathVariable("id") Long id);

    @PutMapping("/api/books/{id}/borrow")
    Book borrowCopy(@PathVariable("id") Long id);

    @PutMapping("/api/books/{id}/return")
    Book returnCopy(@PathVariable("id") Long id);
}
