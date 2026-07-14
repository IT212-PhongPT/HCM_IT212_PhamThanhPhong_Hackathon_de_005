package refactoring;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// ============================================================================
// 1. CLASS DỊCH VỤ CHÍNH (PUBLIC CLASS)
// ============================================================================
public class TransferService {
    private final FeeStrategyFactory feeStrategyFactory;
    private final List<PostTransferAction> postTransferActions;

    // Default Constructor đảm bảo tương thích ngược
    public TransferService() {
        this.feeStrategyFactory = new FeeStrategyFactory();
        this.postTransferActions = new ArrayList<>(Arrays.asList(
            new OtpNotificationAction(),
            new CoreBankingSyncAction()
        ));
    }

    // Constructor Injection phục vụ Loose Coupling, linh hoạt thay đổi cấu hình
    public TransferService(FeeStrategyFactory feeStrategyFactory, List<PostTransferAction> postTransferActions) {
        this.feeStrategyFactory = feeStrategyFactory;
        this.postTransferActions = new ArrayList<>(postTransferActions);
    }

    // Cho phép đăng ký thêm các PostTransferAction mới trong runtime (OCP)
    public void registerPostTransferAction(PostTransferAction action) {
        if (action != null) {
            this.postTransferActions.add(action);
        }
    }

    public Transaction processTransfer(Account fromAcc, Account toAcc, double amount, String transferType) {
        // --- GUARD CLAUSES: Kiểm tra tính hợp lệ của đầu vào ---
        if (fromAcc == null || toAcc == null) {
            throw new IllegalArgumentException("Accounts must not be null");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Transfer amount must be greater than zero");
        }
        if (transferType == null || transferType.trim().isEmpty()) {
            throw new IllegalArgumentException("Transfer type must not be null or empty");
        }

        // 1. Tính toán phí chuyển tiền bằng Strategy Pattern
        FeeStrategy feeStrategy = feeStrategyFactory.getStrategy(transferType);
        double fee = feeStrategy.calculateFee(amount);

        // --- RÀ SOÁT LOGIC: Kiểm tra số dư tài khoản dựa trên tổng số tiền thực trừ (amount + fee) ---
        double totalDeductedAmount = amount + fee;
        if (fromAcc.getBalance() < totalDeductedAmount) {
            throw new RuntimeException("Insufficient balance");
        }

        // 2. Thực thi nghiệp vụ trừ và cộng tiền cốt lõi kèm theo cơ chế Rollback in-memory để đảm bảo tính nhất quán (Atomicity)
        fromAcc.deduct(totalDeductedAmount);
        try {
            toAcc.add(amount);
        } catch (Exception e) {
            // Rollback in-memory: Hoàn lại tiền cho tài khoản nguồn nếu tài khoản đích bị lỗi không cộng được tiền
            fromAcc.add(totalDeductedAmount);
            throw new RuntimeException("Transfer failed during crediting destination account. Transaction rolled back.", e);
        }

        Transaction transaction = new Transaction(fromAcc, toAcc, amount, fee, "SUCCESS");

        // 3. Thực thi các tác vụ phụ sau giao dịch (gửi OTP, đồng bộ Core...)
        for (PostTransferAction action : postTransferActions) {
            try {
                action.execute(transaction);
            } catch (Exception e) {
                // Log lỗi và tiếp tục, tránh việc lỗi của tác vụ phụ làm hỏng giao dịch chuyển tiền đã thành công
                System.err.println("Failed to execute post-transfer action: " + e.getMessage());
            }
        }

        return transaction;
    }
}

// ============================================================================
// 2. STRATEGY PATTERN DÙNG ĐỂ TÍNH PHÍ GIAO DỊCH (Giữ nguyên, chỉ thêm hàm đăng ký mới)
// ============================================================================
interface FeeStrategy {
    double calculateFee(double amount);
}

class InternalFeeStrategy implements FeeStrategy {
    @Override
    public double calculateFee(double amount) {
        return 0; // Miễn phí chuyển khoản nội bộ
    }
}

class NapasFeeStrategy implements FeeStrategy {
    @Override
    public double calculateFee(double amount) {
        return amount < 2000000 ? 2000 : 5000;
    }
}

class SwiftFeeStrategy implements FeeStrategy {
    @Override
    public double calculateFee(double amount) {
        return amount * 0.05 + 50000;
    }
}

class FeeStrategyFactory {
    private final Map<String, FeeStrategy> strategies;

    public FeeStrategyFactory() {
        strategies = new HashMap<>();
        strategies.put("INTERNAL", new InternalFeeStrategy());
        strategies.put("NAPAS_247", new NapasFeeStrategy());
        strategies.put("SWIFT", new SwiftFeeStrategy());
    }

    public FeeStrategyFactory(Map<String, FeeStrategy> customStrategies) {
        this.strategies = new HashMap<>(customStrategies);
    }

    // --- RÀ SOÁT OCP: Cho phép đăng ký thêm Strategy mới ở runtime mà không cần sửa code cũ ---
    public void registerStrategy(String transferType, FeeStrategy strategy) {
        if (transferType != null && strategy != null) {
            strategies.put(transferType, strategy);
        }
    }

    public FeeStrategy getStrategy(String transferType) {
        FeeStrategy strategy = strategies.get(transferType);
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported transfer type: " + transferType);
        }
        return strategy;
    }
}

// ============================================================================
// 3. CÁC TÁC VỤ PHỤ SAU KHI GIAO DỊCH THÀNH CÔNG
// ============================================================================
interface PostTransferAction {
    void execute(Transaction transaction);
}

class OtpNotificationAction implements PostTransferAction {
    @Override
    public void execute(Transaction transaction) {
        System.out.println("Sending OTP to user email...");
    }
}

class CoreBankingSyncAction implements PostTransferAction {
    @Override
    public void execute(Transaction transaction) {
        System.out.println("Syncing transaction to core banking...");
    }
}
