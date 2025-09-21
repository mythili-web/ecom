package com.ecom.config;

/**
 * Application constants.
 */
public final class Constants {

    // Application
    public static final String APP_NAME = "ShettyMart";
    public static final String SYSTEM_USER = "system";
    public static final String DEFAULT_LANGUAGE = "en";
    public static final String ANONYMOUS_USER = "anonymoususer";

    // Regex patterns
    public static final String LOGIN_REGEX = "^(?>[a-zA-Z0-9!$&*+=?^_`{|}~.-]+@[a-zA-Z0-9-]+(?:\\.[a-zA-Z0-9-]+)*)|(?>[_.@A-Za-z0-9-]+)$";

    // Default values
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;
    public static final String DEFAULT_CURRENCY = "INR";
    public static final String DEFAULT_COUNTRY = "India";

    // Order statuses
    public static final String ORDER_STATUS_PENDING = "PENDING";
    public static final String ORDER_STATUS_CONFIRMED = "CONFIRMED";
    public static final String ORDER_STATUS_PROCESSING = "PROCESSING";
    public static final String ORDER_STATUS_SHIPPED = "SHIPPED";
    public static final String ORDER_STATUS_DELIVERED = "DELIVERED";
    public static final String ORDER_STATUS_CANCELLED = "CANCELLED";
    public static final String ORDER_STATUS_RETURNED = "RETURNED";

    // Payment statuses
    public static final String PAYMENT_STATUS_PENDING = "PENDING";
    public static final String PAYMENT_STATUS_COMPLETED = "COMPLETED";
    public static final String PAYMENT_STATUS_FAILED = "FAILED";
    public static final String PAYMENT_STATUS_REFUNDED = "REFUNDED";

    // Notification types
    public static final String NOTIFICATION_TYPE_ORDER = "ORDER";
    public static final String NOTIFICATION_TYPE_PAYMENT = "PAYMENT";
    public static final String NOTIFICATION_TYPE_SHIPPING = "SHIPPING";
    public static final String NOTIFICATION_TYPE_PROMOTION = "PROMOTION";
    public static final String NOTIFICATION_TYPE_SYSTEM = "SYSTEM";

    // Cache names
    public static final String USERS_BY_LOGIN_CACHE = "usersByLogin";
    public static final String USERS_BY_EMAIL_CACHE = "usersByEmail";
    public static final String PRODUCTS_CACHE = "products";
    public static final String CATEGORIES_CACHE = "categories";

    // Security
    public static final String ROLE_ADMIN = "ROLE_ADMIN";
    public static final String ROLE_USER = "ROLE_USER";
    public static final String ROLE_VENDOR = "ROLE_VENDOR";
    public static final String ROLE_SUPPORT = "ROLE_SUPPORT";

    public static final String SUCCESS_MSG = "Success";
    public static final String FAILURE_MSG = "Failure";
    public static final String ACCOUNT_CREATED_SUCCESS_MSG = "Account created successfully";
    public static final String NO_DATA_FOUND_MSG = "No data found";
    public static final String REQUIRED_FIELDS_MISSING = "Required fields missing";
    // DTO validation messages
    public static final String MSG_NAME_REQUIRED = "Name is required";
    public static final String MSG_PHONE_REQUIRED = "Phone number is required";
    public static final String MSG_ADDRESSLINE1_REQUIRED = "Address line1 is required";
    public static final String MSG_CITY_REQUIRED = "City is required";
    public static final String MSG_STATE_REQUIRED = "State is required";
    public static final String MSG_PINCODE_REQUIRED = "Pincode is required";
    public static final String MSG_COUNTRY_REQUIRED = "Country is required";
    public static final String MSG_ADDRESSTYPE_REQUIRED = "Address type is required";
    public static final String MSG_ISDEFAULT_REQUIRED = "isDefault is required";

    // HTTP Status Codes
    public static final int HTTP_OK = 200;
    public static final int HTTP_CREATED = 201;
    public static final int HTTP_BAD_REQUEST = 400;
    public static final int HTTP_UNAUTHORIZED = 401;
    public static final int HTTP_FORBIDDEN = 403;
    public static final int HTTP_NOT_FOUND = 404;
    public static final int HTTP_INTERNAL_ERROR = 500;

    // Email context variables
    public static final String USER = "user";
    public static final String BASE_URL = "baseUrl";
    public static final String APP_NAME_VARIABLE = "appName";

    // Email template names
    public static final String MAIL_TEMPLATE_ECOM_ACTIVATION = "mail/ecom/ecomUserAccountActivationEmail";
    public static final String MAIL_TEMPLATE_USER_REG_OTP = "mail/ecom/ecomUserRegistrationOtpEmail";
    public static final String MAIL_TEMPLATE_ACTIVATION = "mail/activationEmail";
    public static final String MAIL_TEMPLATE_CREATION = "mail/creationEmail";
    public static final String MAIL_TEMPLATE_PASSWORD_RESET = "mail/passwordResetEmail";
    public static final String MAIL_TEMPLATE_PASSWORD_CHANGE = "mail/ecom/ecomUserPasswordChangeEmail";
    public static final String MAIL_TEMPLATE_ORDER_CONFIRMATION = "mail/ecom/order/order-confirmation";

    // Email title keys
    public static final String EMAIL_TITLE_ACTIVATION = "email.activation.title";
    public static final String EMAIL_TITLE_OTP = "email.otp.title";
    public static final String EMAIL_TITLE_REGISTRATION = "email.otp.registration.title";
    public static final String EMAIL_TITLE_PASSWORD_RESET = "email.otp.reset.title";
    public static final String EMAIL_TITLE_CREATION = "email.creation.title";
    public static final String EMAIL_TITLE_RESET = "email.reset.title";
    public static final String EMAIL_TITLE_PASSWORD_CHANGE = "email.password.change.title";
    public static final String EMAIL_TITLE_ORDER_CONFIRMATION = "email.order.confirmation.title";
    public static final String EMAIL_TITLE_ORDER_SHIPPED = "email.order.shipped.title";
    public static final String EMAIL_TITLE_ORDER_DELIVERED = "email.order.delivered.title";
    public static final String EMAIL_TITLE_ORDER_CANCELLED = "email.order.cancelled.title";
    public static final String EMAIL_TITLE_ORDER_REFUNDED = "email.order.refunded.title";
    public static final String EMAIL_TITLE_ORDER_RETURNED = "email.order.returned.title";
    public static final String EMAIL_TITLE_ORDER_PROCESSING = "email.order.processing.title";

    // AuthService related constants
    public static final int OTP_LENGTH = 6;
    public static final int OTP_EXPIRY_MINUTES = 10;
    public static final int MAX_ATTEMPTS = 5;
    public static final String ROLE_CODE_CUSTOMER = "CUSTOMER";
    public static final String ROLE_CODE_VENDOR = "VENDOR";
    public static final String ROLE_CODE_ADMIN = "ADMIN";
    public static final String ROLE_CATEGORY_BUSINESS = "BUSINESS";

    // Authentication error messages
    public static final String USER_NOT_FOUND_MSG = "User not found";
    public static final String USER_NOT_ACTIVATED_MSG = "User account is not activated";
    public static final String USER_PROFILE_NOT_FOUND_MSG = "User profile not found";
    public static final String USER_PROFILE_NOT_ACTIVE_MSG = "User profile is not active";
    public static final String USER_INSUFFICIENT_ROLE_MSG = "User does not have required role (VENDOR or ADMIN)";
    public static final String VENDOR_NOT_FOUND_MSG = "No active vendor found for this user";

    // Cart related constants
    public static final String CART_SESSION_PREFIX = "user-";
    public static final String CART_ACCESS_DENIED_CUSTOMER_MSG = "Access denied: User must be a customer";
    public static final String CART_ITEM_NOT_FOUND_MSG = "Cart item not found";
    public static final String CART_ACCESS_DENIED_MSG = "Access denied";
    public static final String CART_CLEARED_SUCCESS_MSG = "Cart cleared successfully";

    // Payment method codes
    public static final String PAYMENT_METHOD_CODE_COD = "COD";

    // Checkout / Order related constants
    public static final String CART_EMPTY_MSG = "Cart is empty";

    private Constants() {}
}
