package com.ecom.service;

import com.ecom.config.Constants;
import com.ecom.domain.Authority;
import com.ecom.domain.Role;
import com.ecom.domain.User;
import com.ecom.domain.UserProfile;
import com.ecom.domain.UserRole;
import com.ecom.domain.enumeration.RoleCategory;
import com.ecom.repository.AuthorityRepository;
import com.ecom.repository.OtpVerificationRepository;
import com.ecom.repository.RoleRepository;
import com.ecom.repository.UserProfileRepository;
import com.ecom.repository.UserRepository;
import com.ecom.repository.UserRoleRepository;
import com.ecom.repository.search.UserSearchRepository;
import com.ecom.security.AuthoritiesConstants;
import com.ecom.service.dto.RegisterUserRequestDTO;
import com.ecom.service.dto.ResetPasswordRequestDTO;
import com.ecom.service.dto.UserProfileDTO;
import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import javax.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import tech.jhipster.security.RandomUtil;

@Service
@Transactional
public class AuthService {

    private final Logger log = LoggerFactory.getLogger(AuthService.class);

    @Autowired
    private OtpVerificationRepository otpVerificationRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private OtpVerificationService otpVerificationService;

    @Autowired
    private UserProfileService userProfileService;

    @Autowired
    private MailService mailService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserSearchRepository userSearchRepository;

    @Autowired
    private AuthorityRepository authorityRepository;

    @Autowired
    private CacheManager cacheManager;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private UserProfileRepository userProfileRepository;

    private static final int OTP_LENGTH = Constants.OTP_LENGTH;
    private static final int OTP_EXPIRY_MINUTES = Constants.OTP_EXPIRY_MINUTES;
    private static final int MAX_ATTEMPTS = Constants.MAX_ATTEMPTS;

    public void resetPassword(ResetPasswordRequestDTO request) {
        // TODO: Find user and reset password
        userService.completePasswordReset(request.getPassword(), request.getEmail());
    }

    public Object registerEcomUser(RegisterUserRequestDTO request) {
        userRepository
            .findOneByLogin(request.getEmail().toLowerCase())
            .ifPresent(existingUser -> {
                boolean removed = removeNonActivatedUser(existingUser);
                if (!removed) {
                    throw new UsernameAlreadyUsedException();
                }
            });
        userRepository
            .findOneByEmailIgnoreCase(request.getEmail())
            .ifPresent(existingUser -> {
                boolean removed = removeNonActivatedUser(existingUser);
                if (!removed) {
                    throw new EmailAlreadyUsedException();
                }
            });
        User newUser = new User();
        newUser.setLogin(request.getEmail().toLowerCase());
        newUser.setPassword(passwordEncoder.encode(request.getPassword()));
        newUser.setFirstName(request.getFirstName());
        newUser.setLastName(request.getLastName());
        newUser.setEmail(request.getEmail().toLowerCase());
        newUser.setLangKey(Constants.DEFAULT_LANGUAGE);
        newUser.setActivated(true);
        newUser.setActivationKey(RandomUtil.generateActivationKey());
        // Ensure authorities are loaded from DB and set before saving
        Set<Authority> authorities = new HashSet<>();
        Authority userAuthority = authorityRepository.findById(AuthoritiesConstants.USER).orElse(null);
        if (userAuthority != null) {
            authorities.add(userAuthority);
        }
        newUser.setAuthorities(authorities);
        newUser = userRepository.save(newUser);
        userSearchRepository.save(newUser);
        this.clearUserCaches(newUser);
        log.debug("Created Information for User: {}", newUser);

        // Create and persist UserProfile
        UserProfile userProfile = new UserProfile();
        userProfile.setIsEmailVerified(true);
        userProfile.setPreferredLanguage(Constants.DEFAULT_LANGUAGE);
        userProfile.setIsActive(true);
        userProfile.setEmailVerifiedAt(Instant.now());
        userProfile.setCreatedDate(Instant.now());
        userProfile.setUser(newUser);

        userProfileRepository.save(userProfile);

        // Fetch role with code='Customer' and category='BUSINESS'
        Role role = roleRepository
            .findByCodeAndCategory(Constants.ROLE_CODE_CUSTOMER, RoleCategory.valueOf(Constants.ROLE_CATEGORY_BUSINESS))
            .orElseThrow(() -> new RuntimeException("Role with code 'Customer' and category 'BUSINESS' not found"));

        // Create UserRole record
        UserRole userRole = new UserRole();
        userRole.setAssignedAt(Instant.now());
        userRole.setIsActive(true);
        userRole.setApprovedAt(Instant.now());
        userRole.setUser(userProfile);
        userRole.setRole(role);
        userRole.setCreatedDate(Instant.now());

        // Set other required fields as needed

        userRoleRepository.save(userRole);

        // Send activation email using the new template
        mailService.sendEcomUserAccountActivationEmail(newUser);
        return Constants.ACCOUNT_CREATED_SUCCESS_MSG;
    }

    /**
     * Check if a user exists by email.
     */
    public boolean isEmailExists(String email) {
        return userService.findOneByEmailIgnoreCase(email).isPresent();
    }

    private void clearUserCaches(User user) {
        Objects.requireNonNull(cacheManager.getCache(UserRepository.USERS_BY_LOGIN_CACHE)).evict(user.getLogin());
        if (user.getEmail() != null) {
            Objects.requireNonNull(cacheManager.getCache(UserRepository.USERS_BY_EMAIL_CACHE)).evict(user.getEmail());
        }
    }

    private boolean removeNonActivatedUser(User existingUser) {
        if (existingUser.isActivated()) {
            return false;
        }
        userRepository.delete(existingUser);
        userRepository.flush();
        this.clearUserCaches(existingUser);
        return true;
    }
}
