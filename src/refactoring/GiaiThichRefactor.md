PHẦN 2: GIẢI THÍCH CHI TIẾT CÁC PHẦN ĐÃ REFACTOR
1. Áp dụng Strategy Pattern cho việc tính phí (Giải quyết vi phạm OCP)
   Vấn đề cũ: Hàm processTransfer() sử dụng cấu trúc if-else lồng nhau để phân chia cách tính phí theo từng loại giao dịch (INTERNAL, NAPAS_247, SWIFT). Khi cần thêm phương thức mới hoặc đổi biểu phí, ta bắt buộc phải chỉnh sửa trực tiếp mã nguồn của TransferService, dễ dẫn đến lỗi hệ thống và vi phạm nguyên lý Open/Closed (OCP).
   Giải pháp:
   Tách biệt logic tính phí thành interface FeeStrategy và các class cài đặt tương ứng (InternalFeeStrategy, NapasFeeStrategy, SwiftFeeStrategy).
   Sử dụng FeeStrategyFactory để thực hiện tra cứu strategy dựa trên tham số transferType.
   Lợi ích: Khi thêm hình thức chuyển khoản mới (ví dụ: QR_CODE), chỉ cần viết thêm một class QrCodeFeeStrategy implements FeeStrategy và đăng ký vào Factory mà không cần sửa bất kỳ dòng code nào trong TransferService.
2. Tách biệt tác vụ phụ (Giải quyết vi phạm SRP)
   Vấn đề cũ: Hàm processTransfer() thực hiện cả 3 nhiệm vụ khác nhau: trừ tiền tài khoản, gửi OTP và đồng bộ Core Banking. Điều này vi phạm nguyên lý Single Responsibility (SRP) (Class có nhiều hơn một lý do để thay đổi).
   Giải pháp:
   Trừ tiền cốt lõi là nhiệm vụ duy nhất của luồng xử lý giao dịch.
   Tách biệt các tác vụ phụ thông qua interface PostTransferAction. Mọi tác vụ như gửi OTP (OtpNotificationAction) hay đồng bộ dữ liệu (CoreBankingSyncAction) đều implement từ interface này.
   TransferService sẽ nhận vào danh sách List<PostTransferAction> và duyệt qua từng tác vụ để thực hiện.
   Lợi ích: Có thể dễ dàng thêm bớt các tác vụ phụ (như ghi log kiểm toán, gửi tin nhắn SMS biến động số dư, gửi email biên nhận) bằng cách đưa thêm một Action mới vào danh sách truyền vào constructor của TransferService mà không ảnh hưởng tới nghiệp vụ chuyển khoản lõi. Đồng thời, lỗi phát sinh ở tác vụ phụ sẽ được bắt lại (try-catch), không ảnh hưởng tới kết quả giao dịch tiền mặt vốn đã thực thi thành công.
3. Giữ nguyên hành vi Input/Output và tăng tính Unit Testable (Loosely Coupled)
   Chữ ký của phương thức processTransfer(Account fromAcc, Account toAcc, double amount, String transferType) được giữ nguyên hoàn toàn, đảm bảo tính tương thích ngược với mã nguồn cũ.
   Sử dụng Dependency Injection (DI) thông qua Constructor giúp dễ dàng đưa mock objects (như mock FeeStrategyFactory hay mock PostTransferAction) vào kiểm thử riêng lẻ mà không phụ thuộc vào hệ thống gửi mail hay core banking thật.

   Prompt lần 2:
   (2) Giải thích chi tiết phần bổ sung và thay đổi
   Khắc phục lỗi logic kiểm tra số dư:
   Ở phiên bản trước, bước kiểm tra số dư diễn ra trước khi tính phí và chỉ so sánh với amount. Đoạn mã được thay đổi để tính phí trước bằng Strategy Pattern, sau đó dùng totalDeductedAmount = amount + fee để làm căn cứ so sánh điều kiện số dư của fromAcc.
   Cơ chế Rollback giao dịch thủ công (In-Memory Transaction Isolation):
   Bản chất các biến đối tượng Account thay đổi trực tiếp trên bộ nhớ (RAM). Nếu lệnh fromAcc.deduct() chạy thành công nhưng toAcc.add() ném ra một Exception không mong muốn (ví dụ: lỗi nghiệp vụ tài khoản đích bị phong tỏa), số dư của tài khoản nguồn đã bị giảm vô lý.
   Tôi đã bổ sung khối try-catch bao bọc lệnh toAcc.add(amount). Nếu xảy ra lỗi, hệ thống ngay lập tức gọi fromAcc.add(totalDeductedAmount) để hoàn lại toàn bộ số dư đã trừ trước đó cho tài khoản nguồn, đảm bảo tính nguyên tử (Atomicity) của giao dịch.
   Thêm phương thức đăng ký runtime (Đáp ứng OCP tối đa):
   registerStrategy(String transferType, FeeStrategy strategy): Giúp lập trình viên dễ dàng mở rộng thêm các biểu phí tính toán giao dịch mới tại Runtime mà không cần chỉnh sửa hay tái khởi tạo lại class FeeStrategyFactory.
   registerPostTransferAction(PostTransferAction action): Cho phép cấu hình linh động các hoạt động phụ phát sinh sau giao dịch thành công (ví dụ: đăng ký thêm Audit log, gửi SMS thông báo biến động số dư,...) mà hoàn toàn độc lập với phần nghiệp vụ giao dịch lõi.
   Bổ sung các Guard Clauses bảo vệ dữ liệu:
   Kiểm tra điều kiện đầu vào chặt chẽ (Account != null, amount > 0, transferType != null). Điều này ngăn ngừa tối đa lỗi runtime NullPointerException hay các dữ liệu rác đi sâu vào tầng tính toán nghiệp vụ phía sau.
   Khuyến nghị thiết kế hệ thống tài chính:
   Kiểu dữ liệu tiền tệ: Trong thực tế, hệ thống tài chính bắt buộc phải sử dụng BigDecimal thay cho double nhằm tránh sai số khi tính toán số học thập phân (floating-point precision error). Tuy nhiên, vì ràng buộc không thay đổi kiểu dữ liệu đầu vào/đầu ra của hàm processTransfer(), thiết kế trên vẫn bảo toàn kiểu dữ liệu double ban đầu.