package com.example.bench;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class BenchController {
    private final CategoryRepository cats;
    private final ItemRepository items;

    public BenchController(CategoryRepository cats, ItemRepository items) { this.cats = cats; this.items = items; }

    @GetMapping("/categories") public List<Category> categories(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "50") int size) {
        return cats.findAll(PageRequest.of(page, size)).getContent(); }
    @GetMapping("/categories/{id}") public ResponseEntity<Category> category(@PathVariable Long id) {
        return cats.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build()); }
    @PostMapping("/categories") @ResponseStatus(HttpStatus.CREATED) public Category createCategory(@RequestBody Category c) { c.setId(null); return cats.save(c); }
    @PutMapping("/categories/{id}") public ResponseEntity<Category> updateCategory(@PathVariable Long id, @RequestBody Category c) {
        if (!cats.existsById(id)) return ResponseEntity.notFound().build(); c.setId(id); return ResponseEntity.ok(cats.save(c)); }
    @DeleteMapping("/categories/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteCategory(@PathVariable Long id) { cats.deleteById(id); }

    @GetMapping("/items") public List<Item> items(@RequestParam(required = false) Long categoryId, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "50") int size) {
        PageRequest p = PageRequest.of(page, size);
        return (categoryId == null ? items.findAll(p) : items.findByCategoryId(categoryId, p)).getContent(); }
    @GetMapping("/items/{id}") public ResponseEntity<Item> item(@PathVariable Long id) {
        return items.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build()); }
    @PostMapping("/items") @ResponseStatus(HttpStatus.CREATED) public Item createItem(@RequestBody Item i) { i.setId(null); return items.save(i); }
    @PutMapping("/items/{id}") public ResponseEntity<Item> updateItem(@PathVariable Long id, @RequestBody Item i) {
        if (!items.existsById(id)) return ResponseEntity.notFound().build(); i.setId(id); return ResponseEntity.ok(items.save(i)); }
    @DeleteMapping("/items/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteItem(@PathVariable Long id) { items.deleteById(id); }

    @GetMapping("/categories/{id}/items") public List<Item> categoryItems(@PathVariable Long id, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "50") int size) {
        return items.findByCategoryId(id, PageRequest.of(page, size)).getContent(); }
}
