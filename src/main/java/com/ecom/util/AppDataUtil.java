package com.ecom.util;

import com.ecom.config.Constants;
import com.ecom.domain.Cart;
import com.ecom.domain.Product;
import com.ecom.domain.User;
import com.ecom.domain.UserProfile;
import com.ecom.repository.CartRepository;
import com.ecom.repository.ProductRepository;
import com.ecom.repository.UserProfileRepository;
import com.ecom.repository.UserRepository;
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

    // Cart related utility methods start here
    public boolean isCartCreatedByCurrentUser(Long userId) {
        Optional<Cart> opt = cartRepository.findByUserId(userId);
        if (opt.isPresent()) {
            return true;
        }
        return false;
    }

    // Cart related utility methods end here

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
        Optional<UserProfile> profileOpt = userProfileRepository.findByUserLoginIgnoreCase(getCurrentUserLogin());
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
    // product related utility methods end here

}
