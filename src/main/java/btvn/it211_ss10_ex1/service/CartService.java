package btvn.it211_ss10_ex1.service;

import btvn.it211_ss10_ex1.dto.CartItemRequest;
import btvn.it211_ss10_ex1.entity.CartItem;
import btvn.it211_ss10_ex1.repository.CartItemRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class CartService {

    @Autowired
    private CartItemRepository cartItemRepository;

    // Nghiệp vụ chính: Thêm / Cộng dồn sản phẩm vào giỏ hàng
    public CartItem addToCart(CartItemRequest request) {
        log.info("Bắt đầu xử lý thêm giỏ hàng. User: {}, Product: {}, Qty: {}",
                request.getUserId(), request.getProductId(), request.getQuantity());

        Optional<CartItem> existingItem = cartItemRepository.findByUserIdAndProductId(
                request.getUserId(), request.getProductId());

        CartItem cartItem;
        if (existingItem.isPresent()) {
            cartItem = existingItem.get();
            int oldQty = cartItem.getQuantity();
            cartItem.setQuantity(oldQty + request.getQuantity());
            log.info("Sản phẩm đã tồn tại trong giỏ. Tiến hành cộng dồn số lượng: {} -> {}", oldQty, cartItem.getQuantity());
        } else {
            cartItem = new CartItem();
            cartItem.setUserId(request.getUserId());
            cartItem.setProductId(request.getProductId());
            cartItem.setQuantity(request.getQuantity());
            log.info("Sản phẩm chưa có trong giỏ. Tiến hành tạo mới bản ghi.");
        }

        CartItem savedItem = cartItemRepository.save(cartItem);
        log.info("Xử lý thêm giỏ hàng thành công. CartItemID: {}", savedItem.getId());
        return savedItem;
    }

    // CRUD: Lấy danh sách sản phẩm theo User ID
    public List<CartItem> getCartByUserId(String userId) {
        log.info("Truy xuất danh sách giỏ hàng cho User: {}", userId);
        return cartItemRepository.findByUserId(userId);
    }

    // CRUD: Cập nhật trực tiếp số lượng (Dùng cho tính năng sửa số lượng trong trang giỏ hàng)
    public CartItem updateQuantity(Long id, Integer quantity) {
        log.info("Yêu cầu cập nhật số lượng trực tiếp cho mục giỏ hàng ID: {}, Số lượng mới: {}", id, quantity);
        if (quantity <= 0) {
            log.warn("Cảnh báo: Hành vi cập nhật số lượng không hợp lệ (Qty: {}) tại mục ID: {}", quantity, id);
            throw new IllegalArgumentException("Số lượng cập nhật phải lớn hơn 0!");
        }
        CartItem item = cartItemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy mục giỏ hàng tương ứng!"));
        item.setQuantity(quantity);
        return cartItemRepository.save(item);
    }

    // CRUD: Xóa sản phẩm khỏi giỏ hàng
    public void deleteCartItem(Long id) {
        log.info("Yêu cầu xóa mục giỏ hàng ID: {}", id);
        if (!cartItemRepository.existsById(id)) {
            log.warn("Thao tác xóa thất bại: Không tồn tại mục giỏ hàng ID: {}", id);
            throw new RuntimeException("Mục giỏ hàng không tồn tại để xóa!");
        }
        cartItemRepository.deleteById(id);
        log.info("Xóa thành công mục giỏ hàng ID: {}", id);
    }
}