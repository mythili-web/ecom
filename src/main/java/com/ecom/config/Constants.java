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

    // Email templates
    public static final String EMAIL_ACTIVATION_TEMPLATE = "mail/activationEmail";
    public static final String EMAIL_CREATION_TEMPLATE = "mail/creationEmail";
    public static final String EMAIL_PASSWORD_RESET_TEMPLATE = "mail/passwordResetEmail";
    public static final String EMAIL_ORDER_CONFIRMATION_TEMPLATE = "mail/orderConfirmationEmail";
    public static final String EMAIL_ORDER_SHIPPED_TEMPLATE = "mail/orderShippedEmail";
    public static final String EMAIL_ORDER_DELIVERED_TEMPLATE = "mail/orderDeliveredEmail";
    public static final String EMAIL_ORDER_CANCELLED_TEMPLATE = "mail/orderCancelledEmail";
    public static final String EMAIL_WELCOME_TEMPLATE = "mail/welcomeEmail";
    public static final String EMAIL_RETURN_CONFIRMATION_TEMPLATE = "mail/returnConfirmationEmail";
    public static final String EMAIL_GIFT_CARD_TEMPLATE = "mail/giftCardEmail";
    public static final String EMAIL_NEWSLETTER_TEMPLATE = "mail/newsletterEmail";
    public static final String EMAIL_PROMOTION_TEMPLATE = "mail/promotionEmail";
    public static final String EMAIL_SUPPORT_RESPONSE_TEMPLATE = "mail/supportResponseEmail";
    public static final String EMAIL_REGISTRATION_TEMPLATE = "mail/registrationEmail";

    // Email subjects
    public static final String EMAIL_ACTIVATION_SUBJECT = "email.activation.title";
    public static final String EMAIL_CREATION_SUBJECT = "email.activation.title";
    public static final String EMAIL_PASSWORD_RESET_SUBJECT = "email.reset.title";
    public static final String EMAIL_ORDER_CONFIRMATION_SUBJECT = "email.order.confirmation.title";
    public static final String EMAIL_ORDER_SHIPPED_SUBJECT = "email.order.shipped.title";
    public static final String EMAIL_ORDER_DELIVERED_SUBJECT = "email.order.delivered.title";
    public static final String EMAIL_ORDER_CANCELLED_SUBJECT = "email.order.cancelled.title";
    public static final String EMAIL_WELCOME_SUBJECT = "email.welcome.title";
    public static final String EMAIL_RETURN_CONFIRMATION_SUBJECT = "email.return.confirmation.title";
    public static final String EMAIL_GIFT_CARD_SUBJECT = "email.giftcard.title";
    public static final String EMAIL_NEWSLETTER_SUBJECT = "email.newsletter.title";
    public static final String EMAIL_PROMOTION_SUBJECT = "email.promotion.title";
    public static final String EMAIL_SUPPORT_RESPONSE_SUBJECT = "email.support.response.title";
    public static final String EMAIL_REGISTRATION_SUBJECT = "email.registration.title";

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

    // HTTP Status Codes
    public static final int HTTP_OK = 200;
    public static final int HTTP_BAD_REQUEST = 400;
    public static final int HTTP_UNAUTHORIZED = 401;
    public static final int HTTP_FORBIDDEN = 403;
    public static final int HTTP_NOT_FOUND = 404;
    public static final int HTTP_INTERNAL_ERROR = 500;

    private Constants() {}
}
