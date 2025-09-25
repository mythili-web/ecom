package com.ecom.service;

import com.ecom.config.Constants;
import com.ecom.domain.Authority;
import com.ecom.domain.Role;
import com.ecom.domain.User;
import com.ecom.domain.UserProfile;
import com.ecom.domain.UserRole;
import com.ecom.domain.Vendor;
import com.ecom.domain.enumeration.RoleCategory;
import com.ecom.repository.AuthorityRepository;
import com.ecom.repository.OtpVerificationRepository;
import com.ecom.repository.RoleRepository;
import com.ecom.repository.UserProfileRepository;
import com.ecom.repository.UserRepository;
import com.ecom.repository.UserRoleRepository;
import com.ecom.repository.VendorRepository;
import com.ecom.repository.search.UserSearchRepository;
import com.ecom.security.AuthoritiesConstants;
import com.ecom.service.dto.RegisterUserRequestDTO;
import com.ecom.service.dto.RegisterVendorRequestDTO;
import com.ecom.service.dto.ResetPasswordRequestDTO;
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

    // Private class to hold registration parameters
    private static class RegistrationParams {

        String email;
        String password;
        String firstName;
        String lastName;
        boolean activated;
        boolean profileEmailVerified;
        boolean profileIsActive;
        Instant profileEmailVerifiedAt;
        String roleCode;
        boolean userRoleIsActive;
        Instant userRoleApprovedAt;
        boolean isVendor;
        String companyName;
        String phone;
        // Constructor or builder, but for simplicity, use setters or direct access
    }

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

    @Autowired
    private VendorRepository vendorRepository;

    public void resetPassword(ResetPasswordRequestDTO request) {
        userService.completePasswordReset(request.getNewPassword(), request.getEmail());
        // Send password change confirmation email after successful reset
        User user = userRepository.findOneByEmailIgnoreCase(request.getEmail()).orElse(null);
        if (user != null) {
            mailService.sendPasswordChangeEmail(user);
        }
    }

    public Object registerEcomUser(RegisterUserRequestDTO request) {
        RegistrationParams params = new RegistrationParams();
        params.email = request.getEmail();
        params.password = request.getPassword();
        params.firstName = request.getFirstName();
        params.lastName = request.getLastName();
        params.activated = true;
        params.profileEmailVerified = true;
        params.profileIsActive = true;
        params.profileEmailVerifiedAt = Instant.now();
        params.roleCode = Constants.ROLE_CODE_CUSTOMER;
        params.userRoleIsActive = true;
        params.userRoleApprovedAt = Instant.now();
        params.isVendor = false;
        params.companyName = null;
        params.phone = null;
        return registerUserCommon(params);
    }

    public Object registerEcomVendor(RegisterVendorRequestDTO request) {
        RegistrationParams params = new RegistrationParams();
        params.email = request.getEmail();
        params.password = request.getPassword();
        params.firstName = request.getFirstName();
        params.lastName = request.getLastName();
        params.activated = false;
        params.profileEmailVerified = false;
        params.profileIsActive = false;
        params.profileEmailVerifiedAt = null;
        params.roleCode = Constants.ROLE_CODE_VENDOR;
        params.userRoleIsActive = false;
        params.userRoleApprovedAt = null;
        params.isVendor = true;
        params.companyName = request.getCompanyName();
        params.phone = request.getPhone();
        return registerUserCommon(params);
    }

    private Object registerUserCommon(RegistrationParams params) {
        userRepository
            .findOneByLogin(params.email.toLowerCase())
            .ifPresent(existingUser -> {
                boolean removed = removeNonActivatedUser(existingUser);
                if (!removed) {
                    throw new UsernameAlreadyUsedException();
                }
            });
        userRepository
            .findOneByEmailIgnoreCase(params.email)
            .ifPresent(existingUser -> {
                boolean removed = removeNonActivatedUser(existingUser);
                if (!removed) {
                    throw new EmailAlreadyUsedException();
                }
            });
        User newUser = new User();
        newUser.setLogin(params.email.toLowerCase());
        newUser.setPassword(passwordEncoder.encode(params.password));
        newUser.setFirstName(params.firstName);
        newUser.setLastName(params.lastName);
        newUser.setEmail(params.email.toLowerCase());
        newUser.setLangKey(Constants.DEFAULT_LANGUAGE);
        newUser.setActivated(params.activated);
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
        userProfile.setIsEmailVerified(params.profileEmailVerified);
        userProfile.setPreferredLanguage(Constants.DEFAULT_LANGUAGE);
        userProfile.setIsActive(params.profileIsActive);
        userProfile.setEmailVerifiedAt(params.profileEmailVerifiedAt);
        if (null != params.phone && !params.phone.isEmpty()) {
            userProfile.setPhoneNumber(params.phone);
        }
        userProfile.setCreatedDate(Instant.now());
        userProfile.setUser(newUser);

        userProfileRepository.save(userProfile);

        // Fetch role
        Role role = roleRepository
            .findByCodeAndCategory(params.roleCode, RoleCategory.valueOf(Constants.ROLE_CATEGORY_BUSINESS))
            .orElseThrow(() -> new RuntimeException("Role with code '" + params.roleCode + "' and category 'BUSINESS' not found"));

        // Create UserRole record
        UserRole userRole = new UserRole();
        userRole.setAssignedAt(Instant.now());
        userRole.setIsActive(params.userRoleIsActive);
        userRole.setApprovedAt(params.userRoleApprovedAt);
        userRole.setUser(userProfile);
        userRole.setRole(role);
        userRole.setCreatedDate(Instant.now());

        userRoleRepository.save(userRole);

        if (params.isVendor) {
            // Create Vendor record
            Vendor vendor = new Vendor();
            vendor.setName(params.firstName + " " + params.lastName);
            vendor.setCompanyName(params.companyName);
            vendor.setEmail(params.email.toLowerCase());
            vendor.setPhone(params.phone);
            vendor.setIsActive(false);
            vendor.setIsVerified(false);
            vendor.setJoinedDate(Instant.now());
            vendor.setUserProfile(userProfile);

            vendorRepository.save(vendor);
        }

        // Send activation email using the new template
        mailService.sendEcomUserAccountActivationEmail(newUser);
        return Constants.ACCOUNT_CREATED_SUCCESS_MSG;
    }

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
