package btvn.it211_ss10_ex1.repository;

import btvn.it211_ss10_ex1.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    // Tìm kiếm sản phẩm cụ thể trong giỏ của 1 user để xử lý cộng dồn số lượng
    Optional<CartItem> findByUserIdAndProductId(String userId, String productId);

    // Lấy toàn bộ giỏ hàng của một user
    List<CartItem> findByUserId(String userId);
}