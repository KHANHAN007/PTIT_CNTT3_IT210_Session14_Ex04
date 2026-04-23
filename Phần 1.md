1. I/O

Input

productId
quantity
userId

Output

Checkout thành công (đã giữ hàng)
Thanh toán thành công (trừ kho vĩnh viễn)
Hết hàng / hệ thống bận
Hết hạn → tự động hoàn kho
2. Bản chất bài toán
Không được giữ transaction 15 phút
Phải tách thành 2 giai đoạn:
Reserve (giữ hàng tạm)
Commit hoặc Release
Giải pháp 1 – Transaction + trạng thái (Pending)
Ý tưởng
Khi checkout:
Trừ stock ngay
Tạo order = PENDING
Sau đó:
Thanh toán → CONFIRMED
Hết hạn → CANCELLED + hoàn kho
Flow
Begin transaction
Check stock
Trừ stock
Tạo order (PENDING + expiredTime = now + 15 phút)
Commit
Ưu điểm
Đơn giản
Dễ code
Nhược điểm
Cần cơ chế riêng để hoàn kho
Nếu không có scheduler → dễ “kẹt hàng”
Giải pháp 2 – Scheduled Task (khuyên dùng)
Ý tưởng
Không giữ transaction lâu
Dùng job chạy định kỳ (cron)
Flow
Khi checkout:
Transaction ngắn
Trừ stock
Tạo order (PENDING + expiredAt)
Commit
Job chạy mỗi 1 phút:
Tìm order:
status = PENDING && expiredAt < now
Hoàn kho
Set status = CANCELLED
Ưu điểm
Không giữ transaction lâu
Phù hợp hệ thống lớn
Tránh deadlock
Nhược điểm
Phức tạp hơn
Phải xử lý thêm job
Xử lý bẫy dữ liệu
Trường hợp 1: Product bị xóa

→ Khi hoàn kho:

if (product == null) return; // bỏ qua hoặc log
Trường hợp 2: Session timeout

→ Không ảnh hưởng vì:

Dữ liệu đã lưu DB
Job vẫn chạy bình thường
Phần 2 – So sánh
Tiêu chí	Giải pháp 1 (Pending)	Giải pháp 2 (Scheduler)
Tốc độ	Nhanh	Nhanh
An toàn dữ liệu	Trung bình	Cao
Deadlock	Có thể xảy ra	Gần như không
Tài nguyên	Ít	Trung bình
Bảo trì	Dễ	Khó hơn
Chốt lựa chọn

Chọn: Giải pháp 2 (Scheduled Task)

Lý do:
Không dùng long transaction
Chịu tải tốt (flash sale, e-commerce)
An toàn dữ liệu cao
Gợi ý code chính (core)
Entity Order
private String status; // PENDING, CONFIRMED, CANCELLED
private LocalDateTime expiredAt;
Scheduler
@Scheduled(fixedRate = 60000)
public void releaseExpiredOrders() {
    List<Order> orders = orderRepo.findExpired();

    for (Order o : orders) {
        Product p = productRepo.findById(o.getProductId()).orElse(null);
        if (p != null) {
            p.setStock(p.getStock() + o.getQuantity());
        }
        o.setStatus("CANCELLED");
    }
}
Kết luận ngắn
Không dùng transaction dài
Dùng trạng thái + scheduler
Tách rõ: reserve – confirm – release



LUỒNG CHECKOUT
User click "Checkout"
        ↓
Begin Transaction
        ↓
Lấy Product (lock/optimistic)
        ↓
Stock đủ?
   ├── Không → Trả "Hết hàng"
   └── Có
        ↓
Trừ stock
        ↓
Tạo Order (PENDING + expiredAt = now + 15p)
        ↓
Commit
        ↓
Trả "Giữ hàng thành công"


LUỒNG THANH TOÁN
User thanh toán
        ↓
Begin Transaction
        ↓
Tìm Order
        ↓
Order còn hạn?
   ├── Không → Trả "Đã hết hạn"
   └── Có
        ↓
Set status = CONFIRMED
        ↓
CommiT


LUỒNG SCHEDULER
Job chạy mỗi 1 phút
        ↓
Tìm Order (PENDING && expiredAt < now)
        ↓
For each Order:
    ↓
    Begin Transaction
    ↓
    Lấy Product
    ↓
    Product tồn tại?
       ├── Có → + lại stock
       └── Không → bỏ qua
    ↓
    Set Order = CANCELLED
    ↓
    Commit