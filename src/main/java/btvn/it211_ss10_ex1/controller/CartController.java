package btvn.it211_ss10_ex1.controller;

import btvn.it211_ss10_ex1.dto.CartItemRequest;
import btvn.it211_ss10_ex1.entity.CartItem;
import btvn.it211_ss10_ex1.service.CartService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    // Endpoint 1: Thêm sản phẩm vào giỏ hàng
    @PostMapping("/add")
    public ResponseEntity<CartItem> addToCart(@Valid @RequestBody CartItemRequest request) {
        CartItem result = cartService.addToCart(request);
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }

    // Endpoint 2: Lấy danh sách sản phẩm trong giỏ của User
    @GetMapping("/{userId}")
    public ResponseEntity<List<CartItem>> getCartByUserId(@PathVariable String userId) {
        List<CartItem> cartList = cartService.getCartByUserId(userId);
        return ResponseEntity.ok(cartList);
    }

    // Các Endpoint mở rộng để phục vụ trọn vẹn yêu cầu CRUD bổ sung
    @PutMapping("/update/{id}")
    public ResponseEntity<CartItem> updateQuantity(@PathVariable Long id, @RequestParam Integer quantity) {
        return ResponseEntity.ok(cartService.updateQuantity(id, quantity));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteCartItem(@PathVariable Long id) {
        cartService.deleteCartItem(id);
        return ResponseEntity.ok("Đã xóa sản phẩm khỏi giỏ hàng thành công!");
    }

    // Bộ bắt lỗi Validation để ghi nhận hành vi bất thường đầu vào (Bẫy dữ liệu)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);

            // Bắt buộc ghi log lại các hành vi bất thường theo đúng yêu cầu đề bài
            log.warn("Phát hiện dữ liệu đầu vào không hợp lệ tại trường [{}]. Chi tiết: {}", fieldName, errorMessage);
        });

        return ResponseEntity.badRequest().body(errors);
    }
}