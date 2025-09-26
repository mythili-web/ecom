package com.ecom.util;

import com.ecom.config.Constants;
import com.ecom.domain.Cart;
import com.ecom.domain.Country;
import com.ecom.domain.Product;
import com.ecom.domain.ProductPrice;
import com.ecom.domain.User;
import com.ecom.domain.UserProfile;
import com.ecom.domain.enumeration.RoleCode;
import com.ecom.repository.CartRepository;
import com.ecom.repository.CountryRepository;
import com.ecom.repository.ProductPriceRepository;
import com.ecom.repository.ProductRepository;
import com.ecom.repository.UserProfileRepository;
import com.ecom.repository.UserRepository;
import com.ecom.repository.UserRoleRepository;
import com.ecom.security.SecurityUtils;
import com.ecom.web.rest.errors.BaseException;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AppDataUtil {

    private final Logger log = LoggerFactory.getLogger(AppDataUtil.class);

    public AppDataUtil() {
        // Constructor for Spring instantiation
    }

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private ProductPriceRepository productPriceRepository;

    @Autowired
    private CountryRepository countryRepository;

    // user & user profile related utility methods start here

    /**
     * Return current authenticated user's login or throw BaseException(401) when
     * missing.
     *
     * @return current user's login
     */
    public String getCurrentUserLogin() {
        java.util.Optional<String> userLoginOpt = SecurityUtils.getCurrentUserLogin();
        if (userLoginOpt == null || userLoginOpt.isEmpty()) {
            log.error("No authenticated user found in security context");
            throw new BaseException(HttpStatus.UNAUTHORIZED, Constants.FAILURE_MSG);
        }
        return userLoginOpt.get();
    }

    /**
     * Return UserProfileDTO for the given login or throw BaseException(404) when
     * not found.
     *
     * @param login              the user login
     * @param userProfileService service to lookup the profile
     * @return UserProfileDTO
     */
    public UserProfile getCurrentUserProfile() {
        Optional<UserProfile> profileOpt = userProfileRepository.findByUserLoginIgnoreCaseWithRoles(getCurrentUserLogin());
        if (!profileOpt.isPresent()) {
            throw new BaseException(HttpStatus.NOT_FOUND, Constants.NO_DATA_FOUND_MSG);
        }
        return profileOpt.get();
    }

    public User getCurrentUser() {
        Optional<User> userOpt = userRepository.findOneByLogin(getCurrentUserLogin());
        if (!userOpt.isPresent()) {
            log.error("No user found for the login: {}", getCurrentUserLogin());
            throw new BaseException(HttpStatus.NOT_FOUND, Constants.NO_DATA_FOUND_MSG);
        }
        return userOpt.get();
    }

    /**
     * Check if current user has a specific role.
     *
     * @param roleCode the role code to check
     * @return true if user has the role and it's active
     */
    public boolean hasCurrentUserRole(RoleCode roleCode) {
        UserProfile userProfile = getCurrentUserProfile();
        return userRoleRepository
            .findByUserAndIsActiveTrue(userProfile)
            .stream()
            .anyMatch(userRole -> userRole.getRole() != null && roleCode.name().equals(userRole.getRole().getCode()));
    }

    /**
     * Return current user's country ID. If user has no country set, try to get from countryCode.
     * If no country found, return default country ID (England = 1).
     *
     * @return current user's country ID
     */
    public Long getCurrentUserCountryId() {
        UserProfile userProfile = getCurrentUserProfile();

        // First try to get from the country relationship
        if (userProfile.getCountry() != null) {
            return userProfile.getCountry().getId();
        }

        // If no country relationship, try to get from countryCode
        if (userProfile.getCountryCode() != null) {
            Optional<Country> countryOpt = countryRepository.findByCodeIgnoreCase(userProfile.getCountryCode());
            if (countryOpt.isPresent()) {
                return countryOpt.get().getId();
            }
        }

        // Default to England (id = 1) if no country found
        log.warn("No country found for user {}, defaulting to England (id=1)", getCurrentUserLogin());
        return 1L;
    }

    // user & user profile related utility methods end here

    // product related utility methods start here
    public Product getProductById(Long productId) {
        Optional<Product> productOpt = productRepository.findById(productId);
        if (!productOpt.isPresent()) {
            log.error("No product found for the id: {}", productId);
            throw new BaseException(HttpStatus.NOT_FOUND, Constants.NO_DATA_FOUND_MSG);
        }
        return productOpt.get();
    }

    public ProductPrice getProductPriceByProductIdAndCountryId(Long productId, Long countryId) {
        Optional<ProductPrice> productPriceOpt = productPriceRepository.findAvailableByProductIdAndCountryId(productId, countryId);
        if (!productPriceOpt.isPresent()) {
            log.error("No active product price found for productId: {} and countryId: {}", productId, countryId);
            throw new BaseException(HttpStatus.NOT_FOUND, Constants.NO_DATA_FOUND_MSG);
        }
        return productPriceOpt.get();
    }
    // product related utility methods end here

}
