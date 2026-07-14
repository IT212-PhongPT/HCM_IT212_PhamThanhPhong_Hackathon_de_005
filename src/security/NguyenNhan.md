NGUYÊN NHÂN GỐC RỄ (ROOT CAUSE)
Việc ném AccessDeniedException trong JwtAuthenticationFilter trả về mã HTTP 500 thay vì HTTP 403 (JSON) xuất phát từ 2 lý do cốt lõi thuộc về mặt kiến trúc của Servlet Container và Spring Security:

1. Sự phân tách giữa Filter Chain và DispatcherServlet (Spring MVC)
   Filter Chain (bao gồm JwtAuthenticationFilter) hoạt động ở lớp ngoài cùng của tầng Web (Servlet Container).
   DispatcherServlet (tầng Spring MVC) hoạt động phía sau Filter Chain. Cơ chế xử lý ngoại lệ tập trung của Spring MVC như @ControllerAdvice hay @ExceptionHandler được quản lý bởi HandlerExceptionResolver — vốn chỉ bắt được các Exception ném ra từ trong Controllers (sau khi request đã đi qua toàn bộ Filter Chain thành công).
   Do đó, khi một Filter ném ra Exception mà không được bắt lại ngay trong Filter Chain, Exception đó sẽ bị đẩy thẳng ngược lại Servlet Container (ví dụ: Tomcat). Tomcat không hiểu cơ chế Security nên mặc định coi đây là một lỗi hệ thống chưa được xử lý và trả về mã lỗi HTTP 500 (Internal Server Error).
2. Vị trí của ExceptionTranslationFilter trong Security Filter Chain
   Spring Security có một filter chuyên biệt để bắt AccessDeniedException và AuthenticationException là ExceptionTranslationFilter.
   Tuy nhiên, ExceptionTranslationFilter chỉ có khả năng bắt các exception ném ra bởi các Filter nằm phía sau nó trong Filter Chain (điển hình là AuthorizationFilter hoặc FilterSecurityInterceptor).
   Khi cấu hình Custom JWT Filter, chúng ta thường đăng ký nó bằng phương thức .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class). Vị trí này làm cho JwtAuthenticationFilter chạy trước ExceptionTranslationFilter. Khi exception bị ném ra tại đây, ExceptionTranslationFilter chưa được kích hoạt nên hoàn toàn bỏ lọt ngoại lệ này.