# HACKATHON MÔN AI APPLICATION IN ACTION - ĐỀ 005

**Họ tên:** Phạm Thanh Phong
**MSSV:** N24DTCN120

---

## MỤC TIÊU KỸ THUẬT

Sử dụng công cụ AI Antigravity (Gemini 3.5 Flash medium) để giải quyết các vấn đề

## PHẦN 1: TÁI CẤU TRÚC HỆ THỐNG (TransferService)

### LỊCH SỬ PROMPT (PROMPT CHAIN)
**Prompt #1:**
...
[Vai trò] Bạn là một Senior Java Backend Engineer, chuyên gia về Clean code và các nguyên lý SOLID

[Ngữ cảnh] Tôi có một đoạn code TransferService dưới đây đang xử lý tính phí giao dịch bằng if-else lồng nhau (INTERNAL, NAPAS_247, SWIFT)
và đồng thời gửi OTP + đồng bộ Core Banking ngay trong cùng một hàm processTransfer():

public class TransferService {
public Transaction processTransfer(Account fromAcc, Account toAcc, double amount, String transferType) {
if (fromAcc.getBalance() < amount) throw new RuntimeException("Insufficient balance");

        double fee = 0;
        if (transferType.equals("INTERNAL")) {
            fee = 0;
        } else if (transferType.equals("NAPAS_247")) {
            if (amount < 2000000) fee = 2000;
            else fee = 5000;
        } else if (transferType.equals("SWIFT")) {
            fee = amount * 0.05 + 50000; // Phí quốc tế
        }
        
        fromAcc.deduct(amount + fee);
        toAcc.add(amount);
        
        System.out.println("Sending OTP to user email...");
        System.out.println("Syncing transaction to core banking...");
        
        return new Transaction(fromAcc, toAcc, amount, fee, "SUCCESS");
    }
}

[Chức năng] Hãy tái cấu trúc (refactor) lại đoạn code trên để giải quyết việc vi phạm nguyên lý Single Responsibility và Open/Closed.

[Ràng buộc] 
- Bắt buộc module hóa cách tính phí bằng pattern Strategy (FeeStrategy + ccacs implementation)
- Bắt buộc tách các tác vụ phụ (gửi otp, đồng bộ core banking) ra khỏi logic trừ tiền cốt lõi
- Không được thay đổi hành vi input/output của processTransfer()
- Giữ nguyên ngôn ngữ Java, không dùng các thư viện ngoài chuẩn
- Refactor để cấu trúc linh hoạt, dễ bảo trì và mở rộng sao này

[Format] Trả lời gồm 2 phần:
(1) Toàn bộ code đã refactor, chia theo từng file/class
(2) Giải thích chi tiết từng phần đã sửa/ refactor
...

**Prompt #2: (lặp)**
...
[Vai trò] Bạn vẫn là một Senior Java Backend Engineer

[Ngữ cảnh] Đây là file TransferService bạn đã refactor lượt trước + (file refactor đầu)

[Chức năng] Tự tà soát, coi lại kỹ coi còn sai sót nào không.

[Ràng buộc]
- Không sửa lại các class Strategy ở bước 1, chỉ được thêm vào

[Format] Trả lời phần code bổ sung hoặc thay đổi và full code refactor
...

## PHẦN 2: DEBUGGING BẢO MẬT VÀ XỬ LÝ LỖI HỆ THỐNG

### LỊCH SỬ PROMPT (PROMPT CHAIN)
**Prompt #1:**
...
[Vai trò] Bạn là chuyên gia Spring Security, có kinh nghiệm xử lý exception handling trong filter chain

[Ngữ cảnh] JwtAuthenticationFilter kế thừa OncePerRequestFilter, khi user không đủ quyền thì throw AccessDeniedException 
ngay trong doFilterInternal(), nhưng server trả về 500 thay vì 403 JSON chuẩn.
Đây là code JwtAuthentitcationFilter và phần log trích xuất từ server:
[dán code + log]

[Chức năng] Hãy phân tích nguyên nhân gốc rễ vì sao exception ném trong SecurityFilter không được xử lý như lỗi HTTPP chuẩn.

[Ràng buộc] 
- Không dùng try-catch đơn thuần trong doFilterInternall().
- Dùng đúng cơ chế chuẩn của Spring Security
- Response trả về JSON dạng {"error": "FORBIDDEN", "message": "..."}

[Format] Trả lời gồm 3 phần:
(1) Nguyên nhân gốc rễ
(2) Code giải pháp đầy đủ
(3) Lý do try-catch thủ công là cách làm sai
...

**Prompt #2: (lặp)**
...
[Vai trò] Bạn vẫn là chuyên gia Spring Security

[Ngữ cảnh] Đây là CustomAccessDeniedHandler bạn đã đề xuất
[gán code ai đã tạo]

[Chức năng] Viết thêm cấu hình SecurityFilterChain để đăng ký handler này cho toàn bộ ứng dụng

[Ràng buộc]
- Dùng cú pháp Spring Security, không dùng WebSecurityConfigurerAdapter

[Format] Chỉ đưa code cấu hình, kèm chú thích vị trí đặt file
...

## PHẦN 3: PHÂN TÍCH VÀ THIẾT KẾ HỆ THỐNG VỚI AI (Rikkei Digital Bank)

### LỊCH SỬ PROMPT (PROMPT CHAIN)
**Prompt #1:**
...
[Vai trò] Bạn là Solution Architect có kinh nghiệm thiết kế hệ thống ngân hàng số.

[Ngữ cảnh] Mô tả ngữ cảnh theo đề

[Chức năng] hãy đề xuất một bộ Tech Stack đầy đủ (ngôn ngữ, framework back end, database, message queue, công cụ real-time) phù hợp với các yêu cầu trên

[Ràng buộc]
- Bắt buộc đảm bảo tính Consistency cho giao dịch tiền tệ
- Bắt buộc có giải pháp cho phân tích rủi ro/gian lận real-time
- Nêu rõ lý do lựa chonj cho từng thành phần

[Format] Trình bày dạng bảng: Thành phần | Công nghệ đề xuất | Lý do lựa chọn
Sau bảng, viết đoạn văn ngắn tóm tắt luồng hoạt động tổng thể.
...

### Phân tích và giải pháp
Bảng:
Xem trong bangphantich trong docs
TÓM TẮT LUỒNG HOẠT ĐỘNG TỔNG THỂ (OVERALL WORKFLOW)
Khởi tạo giao dịch & Xác thực: Người dùng gửi yêu cầu chuyển tiền từ ứng dụng di động qua API Gateway đi vào dịch vụ TransferService (được bảo vệ bởi Spring Security). Hệ thống truy vấn nhanh Redis để kiểm tra hạn mức sử dụng ngày dựa trên cấp độ KYC (Chưa KYC: tối đa 2 triệu/ngày; Đã KYC: tối đa 500 triệu/ngày).
Tính phí & Trừ tiền (Đảm bảo tính nhất quán): TransferService tính phí giao dịch (miễn phí nếu số dư bình quân tháng lưu ở accounts.avg_balance_monthly trên 10 triệu, ngược lại tính phí bằng Strategy Pattern tương ứng). Quá trình trừ tiền tài khoản gửi và cộng tiền tài khoản nhận được bọc trong một @Transactional của Spring với cơ chế khóa bi quan (Pessimistic Lock) trên PostgreSQL nhằm đảm bảo tính toàn vẹn số dư, không bị lỗi ghi đè đồng thời.
Phát sự kiện (Event Streaming): Ngay sau khi thực hiện chuyển tiền bước đầu, hệ thống lập tức bắn sự kiện TransactionCreatedEvent và UserLoginEvent bất đồng bộ vào Apache Kafka để giải phóng luồng xử lý chính.
Phân tích gian lận & Cảnh báo thời gian thực: Apache Flink lắng nghe luồng sự kiện từ Kafka. Flink thực hiện so khớp chéo vị trí đăng nhập hiện tại trong UserLoginEvent với lịch sử đăng nhập trong bảng user_login_history. Nếu phát hiện bất thường (ví dụ: vị trí địa lý thay đổi đột ngột giữa 2 lần đăng nhập cách nhau thời gian ngắn và có giao dịch giá trị lớn), Flink sẽ kích hoạt cảnh báo, cập nhật trạng thái giao dịch trong PostgreSQL thành HELD_FOR_FRAUD (Tạm giữ giao dịch để kiểm tra).
Thông báo người dùng: Đồng thời, hệ thống gửi thông báo cảnh báo đẩy khẩn cấp qua WebSocket/FCM trực tiếp lên điện thoại của khách hàng để yêu cầu xác minh danh tính hoặc tạm khóa thẻ/tài khoản ngay lập tức.
