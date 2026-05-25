package btvn.it211_ss10_ex1.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CartItemRequest {

    @NotBlank(message = "User ID không được để trống hoặc chỉ chứa khoảng trắng!")
    private String userId;

    @NotBlank(message = "Product ID không được để trống hoặc chỉ chứa khoảng trắng!")
    private String productId;

    @NotNull(message = "Số lượng không được để trống!")
    @Min(value = 1, message = "Số lượng sản phẩm thêm vào giỏ hàng phải lớn hơn hoặc bằng 1!")
    private Integer quantity;
}