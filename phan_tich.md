# Phân tích kỹ thuật: Giải pháp chặn bẫy dữ liệu và Chiến lược ghi Log cho Rikkeistore

### 1. Cơ chế ngăn chặn bẫy dữ liệu đầu vào (Validation)
- **Lỗi số lượng âm/bằng 0:** Sử dụng thuộc tính `@Min(1)` tại tầng DTO để đảm bảo ngay từ khi Request đi qua Controller, hệ thống sẽ tự động từ chối các giá trị `quantity <= 0`.
- **Lỗi dữ liệu trống/rỗng (""):** Sử dụng `@NotBlank` cho `userId` và `productId`. Khác với `@NotNull`, `@NotBlank` sẽ tự động cắt khoảng trắng (trim) và chặn đứng các chuỗi rỗng như `""` hoặc `"   "`.
- **Vị trí xử lý:** Ép buộc chặn tại tầng Controller bằng cách thêm `@Valid` trước `@RequestBody`. Việc chặn sớm giúp giảm tải cho tầng Service và Database, tránh lãng phí tài nguyên CPU cho các yêu cầu không hợp lệ.

### 2. Chiến lược Logging phục vụ truy vết hệ thống
- **Tự động hóa với Lombok:** Sử dụng `@Slf4j` giúp loại bỏ dòng code khởi tạo `LoggerFactory.getLogger(...)` thủ công dài dòng, tránh lỗi copy-paste sai tên Class nguồn log.
- **Tối ưu Parameterized Logging (`{}`):** Tuyệt đối không dùng toán tử `+` để cộng chuỗi. Cú pháp `{}` của SLF4J giúp hệ thống không tốn tài nguyên xử lý/ép kiểu chuỗi nếu cấp độ log (Log Level) tương ứng đang bị tắt trên Production, giảm thiểu tần suất kích hoạt của Garbage Collector (GC).
- **Ghi log có ngữ cảnh:** Mọi hành vi bất thường, luồng bắt đầu xử lý, và kết quả hoàn thành (Thành công/Thất bại) đều được phân cấp rõ ràng (`info` cho hoạt động bình thường, `warn` cho dữ liệu không hợp lệ).