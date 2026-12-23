package com.diploma.diploma_backend.common.config;

import com.diploma.diploma_backend.property.*;
import com.diploma.diploma_backend.tenant.Tenant;
import com.diploma.diploma_backend.tenant.TenantRepository;
import com.diploma.diploma_backend.user.Role;
import com.diploma.diploma_backend.user.User;
import com.diploma.diploma_backend.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class DemoDataSeeder implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PropertyRepository propertyRepository;
    private final PremiseRepository premiseRepository;
    private final TenantRepository tenantRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.count() > 0) {
            return;
        }

        String defaultHash = passwordEncoder.encode("Password123!");
        userRepository.save(User.builder()
                .email("owner@rental.kz")
                .passwordHash(defaultHash)
                .fullName("Property Owner Demo")
                .role(Role.PROPERTY_OWNER)
                .active(true)
                .build());
        userRepository.save(User.builder()
                .email("manager@rental.kz")
                .passwordHash(defaultHash)
                .fullName("Rental Manager Demo")
                .role(Role.RENTAL_MANAGER)
                .active(true)
                .build());
        userRepository.save(User.builder()
                .email("accountant@rental.kz")
                .passwordHash(defaultHash)
                .fullName("Accountant Demo")
                .role(Role.ACCOUNTANT)
                .active(true)
                .build());

        Property bcAlmaty = propertyRepository.save(Property.builder()
                .name("BC Almaty Plaza")
                .address("Al-Farabi Ave 77/8")
                .location("Bostandyk")
                .propertyType(PropertyType.OFFICE)
                .build());

        Property warehousePark = propertyRepository.save(Property.builder()
                .name("Almaty Logistics Hub")
                .address("Ryskulov Ave 143")
                .location("Zhetysu")
                .propertyType(PropertyType.WAREHOUSE)
                .build());

        premiseRepository.save(Premise.builder()
                .property(bcAlmaty)
                .code("A101")
                .premiseType(PremiseType.OFFICE)
                .areaSqm(new BigDecimal("120.00"))
                .floor(2)
                .renovationCondition(RenovationCondition.EXCELLENT)
                .build());

        premiseRepository.save(Premise.builder()
                .property(bcAlmaty)
                .code("A205")
                .premiseType(PremiseType.OFFICE)
                .areaSqm(new BigDecimal("85.50"))
                .floor(3)
                .renovationCondition(RenovationCondition.GOOD)
                .build());

        premiseRepository.save(Premise.builder()
                .property(warehousePark)
                .code("W-01")
                .premiseType(PremiseType.WAREHOUSE)
                .areaSqm(new BigDecimal("450.00"))
                .floor(1)
                .renovationCondition(RenovationCondition.STANDARD)
                .build());

        tenantRepository.save(Tenant.builder()
                .name("TOO Tech Solutions KZ")
                .phone("+7 701 555 0101")
                .email("info@techsolutions.kz")
                .contactPerson("Alisher Nurpeisov")
                .build());

        tenantRepository.save(Tenant.builder()
                .name("TOO Steppe Logistics")
                .phone("+7 702 555 0202")
                .email("office@steppelogistics.kz")
                .contactPerson("Dana Suleimenova")
                .build());

        log.info("Demo data initialized: 3 users (owner/manager/accountant@rental.kz), 2 properties, 3 premises, 2 tenants.");
    }
}
