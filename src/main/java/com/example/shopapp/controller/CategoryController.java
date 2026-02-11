package com.example.shopapp.controller;

import com.example.shopapp.dtos.request.CategoryDTO;
import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/categories")
//@Validated
public class CategoryController {
    // method đầu tiên hiển thị all Category
    @GetMapping("")
    //public-giá trị trả về là 1 đối tượng ReponseEntity và dataType tra ve là 1 String - tên ham
    // https:localhost:8088/api/v1/categories?page=1&limit=10
    public ResponseEntity<String> getAllCategories(
            @RequestParam("page") int page,
            @RequestParam("limit") int limit
    ) {
//        return ResponseEntity.ok("get all categories with page: "+page+" and limit: "+limit);
        return ResponseEntity.ok(String.format("get all categories with page: %d and limit: %d",page, limit));
    } //ReponseEntity.ok => tuc là trả ve thành công

    @PostMapping("")
    public ResponseEntity<?> insertCategory(
            @Valid @RequestBody CategoryDTO categoryDTO,
            BindingResult bindingResult) {
        if(bindingResult.hasErrors()){
            List<String> errorMessages = bindingResult.getFieldErrors()
                    .stream()
//                    .map(fieldError -> fieldError.getDefaultMessage())
                    // co the thay bang
                    .map(FieldError::getDefaultMessage)
                    .toList();
            return ResponseEntity.badRequest().body(errorMessages);
        }
        return ResponseEntity.ok("add category "+categoryDTO.getName());
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updateCategory(@PathVariable Long id) {
        return ResponseEntity.ok("update category with id: "+id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCategory(@PathVariable Long id) {
        return ResponseEntity.ok("delete category with id: "+id);
    }

}
