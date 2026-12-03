package com.bql.feedback.config;

import com.bql.feedback.model.AccountStatus;
import com.bql.feedback.model.Department;
import com.bql.feedback.model.Role;
import com.bql.feedback.model.Staff;
import com.bql.feedback.model.UserAccount;
import com.bql.feedback.repository.StaffRepository;
import com.bql.feedback.repository.UserAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Tự động tạo tài khoản Admin mặc định (admin / 123456) nếu chưa tồn tại khi khởi động ứng dụng.
 */
@Component
@ConditionalOnProperty(name = "app.seed.admin.enabled", havingValue = "true", matchIfMissing = true)
public class AdminAccountInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminAccountInitializer.class);

    private final StaffRepository staffRepository;
    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminAccountInitializer(
            StaffRepository staffRepository,
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.staffRepository = staffRepository;
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userAccountRepository.existsByUsername("admin")) {
            return;
        }
        Staff staff = staffRepository.save(
                new Staff(null, "Quản trị viên BQL", Role.CS_MANAGER, Department.CUSTOMER_SERVICE, true)
        );
        UserAccount adminAccount = new UserAccount(
                null,
                "admin",
                passwordEncoder.encode("123456"),
                Role.CS_MANAGER,
                null,
                staff.getId(),
                true,
                LocalDateTime.now()
        );
        adminAccount.setAccountStatus(AccountStatus.APPROVED);
        userAccountRepository.save(adminAccount);
        log.info("Đã khởi tạo tài khoản Admin mặc định: username=admin (role=CS_MANAGER)");
    }
}
