package com.ecom.service;

import com.ecom.config.Constants;
import com.ecom.domain.User;
import com.ecom.domain.UserProfile;
import com.ecom.domain.enumeration.OtpPurpose;
import com.ecom.service.dto.OrderDTO;
import com.ecom.service.dto.OrderItemDTO;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring5.SpringTemplateEngine;
import tech.jhipster.config.JHipsterProperties;

/**
 * Service for sending emails.
 * <p>
 * We use the {@link Async} annotation to send emails asynchronously.
 */
@Service
public class MailService {

    private final Logger log = LoggerFactory.getLogger(MailService.class);

    private final JHipsterProperties jHipsterProperties;
    private final JavaMailSender javaMailSender;
    private final MessageSource messageSource;
    private final SpringTemplateEngine templateEngine;
    private final org.springframework.core.env.Environment environment;

    public MailService(
        JHipsterProperties jHipsterProperties,
        JavaMailSender javaMailSender,
        MessageSource messageSource,
        SpringTemplateEngine templateEngine,
        org.springframework.core.env.Environment environment
    ) {
        this.jHipsterProperties = jHipsterProperties;
        this.javaMailSender = javaMailSender;
        this.messageSource = messageSource;
        this.templateEngine = templateEngine;
        this.environment = environment;
    }

    @Async
    public void sendEmail(String to, String subject, String content, boolean isMultipart, boolean isHtml) {
        log.debug(
            "Send email[multipart '{}' and html '{}'] to '{}' with subject '{}' and content={}",
            isMultipart,
            isHtml,
            to,
            subject,
            content
        );

        // Prepare message using a Spring helper
        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        try {
            MimeMessageHelper message = new MimeMessageHelper(mimeMessage, isMultipart, StandardCharsets.UTF_8.name());
            message.setTo(to);
            message.setFrom(jHipsterProperties.getMail().getFrom());
            message.setSubject(subject);
            message.setText(content, isHtml);
            javaMailSender.send(mimeMessage);
            log.debug("Sent email to User '{}'", to);
        } catch (MailException | MessagingException e) {
            log.warn("Email could not be sent to user '{}'", to, e);
        }
    }

    @Async
    public void sendEmailFromTemplate(User user, String templateName, String titleKey) {
        if (user.getEmail() == null) {
            log.debug("Email doesn't exist for user '{}'", user.getLogin());
            return;
        }
        String langKey = user.getLangKey();
        if (langKey == null || langKey.isEmpty()) {
            langKey = Constants.DEFAULT_LANGUAGE;
        }
        Locale locale = Locale.forLanguageTag(langKey);
        Context context = new Context(locale);
        context.setVariable(Constants.USER, user);
        context.setVariable(Constants.BASE_URL, jHipsterProperties.getMail().getBaseUrl());
        String content = templateEngine.process(templateName, context);
        String subject = messageSource.getMessage(titleKey, null, locale);
        sendEmail(user.getEmail(), subject, content, false, true);
    }

    @Async
    public void sendEmailFromTemplateWithContext(User user, String templateName, String titleKey, Map<String, Object> contextVariables) {
        sendEmailFromTemplateWithContext(user, templateName, titleKey, null, contextVariables);
    }

    @Async
    public void sendEmailFromTemplateWithContext(
        User user,
        String templateName,
        String titleKey,
        Object[] titleParams,
        Map<String, Object> contextVariables
    ) {
        if (user == null || user.getEmail() == null) {
            log.debug("Email or user doesn't exist");
            return;
        }
        String langKey = Constants.DEFAULT_LANGUAGE;
        Locale locale = Locale.forLanguageTag(langKey);
        Context context = new Context(locale);
        context.setVariable(Constants.USER, user);
        context.setVariable(Constants.BASE_URL, jHipsterProperties.getMail().getBaseUrl());
        String appName = environment.getProperty("APP_NAME", Constants.APP_NAME);
        context.setVariable(Constants.APP_NAME_VARIABLE, appName);
        if (contextVariables != null) {
            for (Map.Entry<String, Object> entry : contextVariables.entrySet()) {
                context.setVariable(entry.getKey(), entry.getValue());
            }
        }
        String content = templateEngine.process(templateName, context);
        String subject = messageSource.getMessage(titleKey, titleParams, locale);
        sendEmail(user.getEmail(), subject, content, false, true);
    }

    @Async
    public void sendEcomUserAccountActivationEmail(User user) {
        log.debug("Sending ecom user account activation email to '{}'", user.getEmail());
        sendEmailFromTemplate(user, Constants.MAIL_TEMPLATE_ECOM_ACTIVATION, Constants.EMAIL_TITLE_ACTIVATION);
    }

    /**
     * Send OTP email for user registration using the dedicated template.
     * @param email the recipient email address
     * @param otp the OTP value
     * @param verificationUrl the verification URL
     */
    //@Async
    public void sendUserRegistrationOtpEmail(String email, String otp, String verificationUrl, OtpPurpose purpose) {
        if (email == null || email.isEmpty()) {
            log.debug("Email is missing");
            return;
        }
        Map<String, Object> contextVariables = new java.util.HashMap<>();
        contextVariables.put("otp", otp);
        contextVariables.put("verificationUrl", verificationUrl);
        Locale locale = Locale.forLanguageTag(Constants.DEFAULT_LANGUAGE); // Use langKey from Constants
        Context context = new Context(locale);
        context.setVariable(Constants.APP_NAME_VARIABLE, environment.getProperty("APP_NAME", Constants.APP_NAME));
        for (Map.Entry<String, Object> entry : contextVariables.entrySet()) {
            context.setVariable(entry.getKey(), entry.getValue());
        }
        String content = templateEngine.process(Constants.MAIL_TEMPLATE_USER_REG_OTP, context);
        String titleMsg = "";
        if (purpose == OtpPurpose.REGISTRATION) {
            titleMsg = Constants.EMAIL_TITLE_REGISTRATION;
        } else if (purpose == OtpPurpose.PASSWORD_RESET) {
            titleMsg = Constants.EMAIL_TITLE_PASSWORD_RESET;
        }
        String subject = messageSource.getMessage(titleMsg, null, locale);
        sendEmail(email, subject, content, false, true);
    }

    /**
     * Sends the default activation email to the user using the standard template.
     * @param user the user to send the activation email to
     */
    @Async
    public void sendActivationEmail(User user) {
        log.debug("Sending activation email to '{}'", user.getEmail());
        sendEmailFromTemplate(user, Constants.MAIL_TEMPLATE_ACTIVATION, Constants.EMAIL_TITLE_ACTIVATION);
    }

    /**
     * Sends the user creation email to the user using the standard template.
     * @param user the user to send the creation email to
     */
    @Async
    public void sendCreationEmail(User user) {
        log.debug("Sending creation email to '{}'", user.getEmail());
        sendEmailFromTemplate(user, Constants.MAIL_TEMPLATE_CREATION, Constants.EMAIL_TITLE_CREATION);
    }

    /**
     * Sends the password reset email to the user using the standard template.
     * @param user the user to send the password reset email to
     */
    @Async
    public void sendPasswordResetMail(User user) {
        log.debug("Sending password reset email to '{}'", user.getEmail());
        sendEmailFromTemplate(user, Constants.MAIL_TEMPLATE_PASSWORD_RESET, Constants.EMAIL_TITLE_RESET);
    }

    /**
     * Sends the password change confirmation email to the user using the ecom template.
     * @param user the user to send the password change email to
     */
    @Async
    public void sendPasswordChangeEmail(User user) {
        log.debug("Sending password change confirmation email to '{}'", user.getEmail());
        if (user.getEmail() == null) {
            log.debug("Email doesn't exist for user '{}'", user.getLogin());
            return;
        }
        String langKey = user.getLangKey();
        if (langKey == null || langKey.isEmpty()) {
            langKey = Constants.DEFAULT_LANGUAGE;
        }
        Locale locale = Locale.forLanguageTag(langKey);
        Context context = new Context(locale);
        context.setVariable(Constants.USER, user);
        context.setVariable(Constants.BASE_URL, jHipsterProperties.getMail().getBaseUrl());
        context.setVariable(Constants.APP_NAME_VARIABLE, environment.getProperty("APP_NAME", Constants.APP_NAME));
        context.setVariable("loginUrl", jHipsterProperties.getMail().getBaseUrl());
        context.setVariable("year", java.time.Year.now().getValue());
        context.setVariable(
            "changeDate",
            java.time.format.DateTimeFormatter.ofPattern("MMMM dd, yyyy 'at' HH:mm").format(java.time.LocalDateTime.now())
        );
        String content = templateEngine.process(Constants.MAIL_TEMPLATE_PASSWORD_CHANGE, context);
        String subject = messageSource.getMessage(Constants.EMAIL_TITLE_PASSWORD_CHANGE, null, locale);
        sendEmail(user.getEmail(), subject, content, false, true);
    }

    /**
     * Sends order confirmation email to the user.
     * @param user the user to send the order confirmation email to
     * @param orderDTO the order details
     */
    @Async
    public void sendOrderConfirmationEmail(UserProfile user, OrderDTO orderDTO) {
        if (user == null || user.getUser() == null || user.getUser().getEmail() == null) {
            log.debug("User or email doesn't exist for order confirmation");
            return;
        }

        log.debug("Sending order confirmation email to '{}' for order '{}'", user.getUser().getEmail(), orderDTO.getOrderNumber());

        Map<String, Object> contextVariables = new java.util.HashMap<>();
        contextVariables.put("orderNumber", orderDTO.getOrderNumber());
        contextVariables.put("orderDate", orderDTO.getOrderDate());
        contextVariables.put("status", orderDTO.getStatus());
        contextVariables.put("paymentStatus", orderDTO.getPaymentStatus());
        contextVariables.put("totalAmount", orderDTO.getTotalAmount());
        contextVariables.put("discountAmount", orderDTO.getDiscountAmount());
        contextVariables.put("taxAmount", orderDTO.getTaxAmount());
        contextVariables.put("shippingAmount", orderDTO.getShippingAmount());
        contextVariables.put("finalAmount", orderDTO.getFinalAmount());
        contextVariables.put("currency", orderDTO.getCurrency());
        contextVariables.put("shippingMethod", orderDTO.getShippingMethod());
        contextVariables.put("trackingNumber", orderDTO.getTrackingNumber());
        contextVariables.put("estimatedDelivery", orderDTO.getEstimatedDelivery());
        contextVariables.put("actualDelivery", orderDTO.getActualDelivery());
        contextVariables.put("isGift", orderDTO.getIsGift());
        contextVariables.put("giftMessage", orderDTO.getGiftMessage());
        contextVariables.put("couponCode", orderDTO.getCouponCode());
        contextVariables.put("items", orderDTO.getItems());
        contextVariables.put("addresses", orderDTO.getAddresses());
        contextVariables.put("payments", orderDTO.getPayments());
        contextVariables.put("baseUrl", jHipsterProperties.getMail().getBaseUrl());

        sendEmailFromTemplateWithContext(
            user.getUser(),
            Constants.MAIL_TEMPLATE_ORDER_CONFIRMATION,
            Constants.EMAIL_TITLE_ORDER_CONFIRMATION,
            new Object[] { orderDTO.getOrderNumber() },
            contextVariables
        );
    }

    @Async
    public void sendOrderShippedEmail(UserProfile user, OrderDTO orderDTO) {
        if (user == null || user.getUser() == null || user.getUser().getEmail() == null) {
            log.debug("User or email doesn't exist for order shipped email");
            return;
        }

        log.debug("Sending order shipped email to '{}' for order '{}'", user.getUser().getEmail(), orderDTO.getOrderNumber());

        Map<String, Object> contextVariables = new java.util.HashMap<>();
        contextVariables.put("orderNumber", orderDTO.getOrderNumber());
        contextVariables.put("orderDate", orderDTO.getOrderDate());
        contextVariables.put("status", orderDTO.getStatus());
        contextVariables.put("paymentStatus", orderDTO.getPaymentStatus());
        contextVariables.put("totalAmount", orderDTO.getTotalAmount());
        contextVariables.put("discountAmount", orderDTO.getDiscountAmount());
        contextVariables.put("taxAmount", orderDTO.getTaxAmount());
        contextVariables.put("shippingAmount", orderDTO.getShippingAmount());
        contextVariables.put("finalAmount", orderDTO.getFinalAmount());
        contextVariables.put("currency", orderDTO.getCurrency());
        contextVariables.put("shippingMethod", orderDTO.getShippingMethod());
        contextVariables.put("trackingNumber", orderDTO.getTrackingNumber());
        contextVariables.put("estimatedDelivery", orderDTO.getEstimatedDelivery());
        contextVariables.put("actualDelivery", orderDTO.getActualDelivery());
        contextVariables.put("isGift", orderDTO.getIsGift());
        contextVariables.put("giftMessage", orderDTO.getGiftMessage());
        contextVariables.put("couponCode", orderDTO.getCouponCode());
        contextVariables.put("items", orderDTO.getItems());
        contextVariables.put("addresses", orderDTO.getAddresses());
        contextVariables.put("payments", orderDTO.getPayments());
        contextVariables.put("baseUrl", jHipsterProperties.getMail().getBaseUrl());

        sendEmailFromTemplateWithContext(
            user.getUser(),
            "mail/ecom/order/order-shipped",
            Constants.EMAIL_TITLE_ORDER_SHIPPED,
            new Object[] { orderDTO.getOrderNumber() },
            contextVariables
        );
    }

    @Async
    public void sendOrderDeliveredEmail(UserProfile user, OrderDTO orderDTO) {
        if (user == null || user.getUser() == null || user.getUser().getEmail() == null) {
            log.debug("User or email doesn't exist for order delivered email");
            return;
        }

        log.debug("Sending order delivered email to '{}' for order '{}'", user.getUser().getEmail(), orderDTO.getOrderNumber());

        Map<String, Object> contextVariables = new java.util.HashMap<>();
        contextVariables.put("orderNumber", orderDTO.getOrderNumber());
        contextVariables.put("orderDate", orderDTO.getOrderDate());
        contextVariables.put("status", orderDTO.getStatus());
        contextVariables.put("paymentStatus", orderDTO.getPaymentStatus());
        contextVariables.put("totalAmount", orderDTO.getTotalAmount());
        contextVariables.put("discountAmount", orderDTO.getDiscountAmount());
        contextVariables.put("taxAmount", orderDTO.getTaxAmount());
        contextVariables.put("shippingAmount", orderDTO.getShippingAmount());
        contextVariables.put("finalAmount", orderDTO.getFinalAmount());
        contextVariables.put("currency", orderDTO.getCurrency());
        contextVariables.put("shippingMethod", orderDTO.getShippingMethod());
        contextVariables.put("trackingNumber", orderDTO.getTrackingNumber());
        contextVariables.put("estimatedDelivery", orderDTO.getEstimatedDelivery());
        contextVariables.put("actualDelivery", orderDTO.getActualDelivery());
        contextVariables.put("isGift", orderDTO.getIsGift());
        contextVariables.put("giftMessage", orderDTO.getGiftMessage());
        contextVariables.put("couponCode", orderDTO.getCouponCode());
        contextVariables.put("items", orderDTO.getItems());
        contextVariables.put("addresses", orderDTO.getAddresses());
        contextVariables.put("payments", orderDTO.getPayments());
        contextVariables.put("baseUrl", jHipsterProperties.getMail().getBaseUrl());

        sendEmailFromTemplateWithContext(
            user.getUser(),
            "mail/ecom/order/order-delivered",
            Constants.EMAIL_TITLE_ORDER_DELIVERED,
            new Object[] { orderDTO.getOrderNumber() },
            contextVariables
        );
    }

    @Async
    public void sendOrderCancelledEmail(UserProfile user, OrderDTO orderDTO) {
        if (user == null || user.getUser() == null || user.getUser().getEmail() == null) {
            log.debug("User or email doesn't exist for order cancelled email");
            return;
        }

        log.debug("Sending order cancelled email to '{}' for order '{}'", user.getUser().getEmail(), orderDTO.getOrderNumber());

        Map<String, Object> contextVariables = new java.util.HashMap<>();
        contextVariables.put("orderNumber", orderDTO.getOrderNumber());
        contextVariables.put("orderDate", orderDTO.getOrderDate());
        contextVariables.put("status", orderDTO.getStatus());
        contextVariables.put("paymentStatus", orderDTO.getPaymentStatus());
        contextVariables.put("totalAmount", orderDTO.getTotalAmount());
        contextVariables.put("discountAmount", orderDTO.getDiscountAmount());
        contextVariables.put("taxAmount", orderDTO.getTaxAmount());
        contextVariables.put("shippingAmount", orderDTO.getShippingAmount());
        contextVariables.put("finalAmount", orderDTO.getFinalAmount());
        contextVariables.put("currency", orderDTO.getCurrency());
        contextVariables.put("shippingMethod", orderDTO.getShippingMethod());
        contextVariables.put("trackingNumber", orderDTO.getTrackingNumber());
        contextVariables.put("estimatedDelivery", orderDTO.getEstimatedDelivery());
        contextVariables.put("actualDelivery", orderDTO.getActualDelivery());
        contextVariables.put("isGift", orderDTO.getIsGift());
        contextVariables.put("giftMessage", orderDTO.getGiftMessage());
        contextVariables.put("couponCode", orderDTO.getCouponCode());
        contextVariables.put("items", orderDTO.getItems());
        contextVariables.put("addresses", orderDTO.getAddresses());
        contextVariables.put("payments", orderDTO.getPayments());
        contextVariables.put("baseUrl", jHipsterProperties.getMail().getBaseUrl());

        sendEmailFromTemplateWithContext(
            user.getUser(),
            "mail/ecom/order/order-cancelled",
            Constants.EMAIL_TITLE_ORDER_CANCELLED,
            new Object[] { orderDTO.getOrderNumber() },
            contextVariables
        );
    }

    @Async
    public void sendOrderRefundedEmail(UserProfile user, OrderDTO orderDTO) {
        if (user == null || user.getUser() == null || user.getUser().getEmail() == null) {
            log.debug("User or email doesn't exist for order refunded email");
            return;
        }

        log.debug("Sending order refunded email to '{}' for order '{}'", user.getUser().getEmail(), orderDTO.getOrderNumber());

        Map<String, Object> contextVariables = new java.util.HashMap<>();
        contextVariables.put("orderNumber", orderDTO.getOrderNumber());
        contextVariables.put("orderDate", orderDTO.getOrderDate());
        contextVariables.put("status", orderDTO.getStatus());
        contextVariables.put("paymentStatus", orderDTO.getPaymentStatus());
        contextVariables.put("totalAmount", orderDTO.getTotalAmount());
        contextVariables.put("discountAmount", orderDTO.getDiscountAmount());
        contextVariables.put("taxAmount", orderDTO.getTaxAmount());
        contextVariables.put("shippingAmount", orderDTO.getShippingAmount());
        contextVariables.put("finalAmount", orderDTO.getFinalAmount());
        contextVariables.put("currency", orderDTO.getCurrency());
        contextVariables.put("shippingMethod", orderDTO.getShippingMethod());
        contextVariables.put("trackingNumber", orderDTO.getTrackingNumber());
        contextVariables.put("estimatedDelivery", orderDTO.getEstimatedDelivery());
        contextVariables.put("actualDelivery", orderDTO.getActualDelivery());
        contextVariables.put("isGift", orderDTO.getIsGift());
        contextVariables.put("giftMessage", orderDTO.getGiftMessage());
        contextVariables.put("couponCode", orderDTO.getCouponCode());
        contextVariables.put("items", orderDTO.getItems());
        contextVariables.put("addresses", orderDTO.getAddresses());
        contextVariables.put("payments", orderDTO.getPayments());
        contextVariables.put("baseUrl", jHipsterProperties.getMail().getBaseUrl());

        sendEmailFromTemplateWithContext(
            user.getUser(),
            "mail/ecom/order/order-refunded",
            Constants.EMAIL_TITLE_ORDER_REFUNDED,
            new Object[] { orderDTO.getOrderNumber() },
            contextVariables
        );
    }

    @Async
    public void sendOrderReturnedEmail(UserProfile user, OrderDTO orderDTO) {
        if (user == null || user.getUser() == null || user.getUser().getEmail() == null) {
            log.debug("User or email doesn't exist for order returned email");
            return;
        }

        log.debug("Sending order returned email to '{}' for order '{}'", user.getUser().getEmail(), orderDTO.getOrderNumber());

        Map<String, Object> contextVariables = new java.util.HashMap<>();
        contextVariables.put("orderNumber", orderDTO.getOrderNumber());
        contextVariables.put("orderDate", orderDTO.getOrderDate());
        contextVariables.put("status", orderDTO.getStatus());
        contextVariables.put("paymentStatus", orderDTO.getPaymentStatus());
        contextVariables.put("totalAmount", orderDTO.getTotalAmount());
        contextVariables.put("discountAmount", orderDTO.getDiscountAmount());
        contextVariables.put("taxAmount", orderDTO.getTaxAmount());
        contextVariables.put("shippingAmount", orderDTO.getShippingAmount());
        contextVariables.put("finalAmount", orderDTO.getFinalAmount());
        contextVariables.put("currency", orderDTO.getCurrency());
        contextVariables.put("shippingMethod", orderDTO.getShippingMethod());
        contextVariables.put("trackingNumber", orderDTO.getTrackingNumber());
        contextVariables.put("estimatedDelivery", orderDTO.getEstimatedDelivery());
        contextVariables.put("actualDelivery", orderDTO.getActualDelivery());
        contextVariables.put("isGift", orderDTO.getIsGift());
        contextVariables.put("giftMessage", orderDTO.getGiftMessage());
        contextVariables.put("couponCode", orderDTO.getCouponCode());
        contextVariables.put("items", orderDTO.getItems());
        contextVariables.put("addresses", orderDTO.getAddresses());
        contextVariables.put("payments", orderDTO.getPayments());
        contextVariables.put("baseUrl", jHipsterProperties.getMail().getBaseUrl());

        sendEmailFromTemplateWithContext(
            user.getUser(),
            "mail/ecom/order/order-returned",
            Constants.EMAIL_TITLE_ORDER_RETURNED,
            new Object[] { orderDTO.getOrderNumber() },
            contextVariables
        );
    }

    @Async
    public void sendOrderProcessingEmail(UserProfile user, OrderDTO orderDTO) {
        if (user == null || user.getUser() == null || user.getUser().getEmail() == null) {
            log.debug("User or email doesn't exist for order processing email");
            return;
        }

        log.debug("Sending order processing email to '{}' for order '{}'", user.getUser().getEmail(), orderDTO.getOrderNumber());

        Map<String, Object> contextVariables = new java.util.HashMap<>();
        contextVariables.put("orderNumber", orderDTO.getOrderNumber());
        contextVariables.put("orderDate", orderDTO.getOrderDate());
        contextVariables.put("status", orderDTO.getStatus());
        contextVariables.put("paymentStatus", orderDTO.getPaymentStatus());
        contextVariables.put("totalAmount", orderDTO.getTotalAmount());
        contextVariables.put("discountAmount", orderDTO.getDiscountAmount());
        contextVariables.put("taxAmount", orderDTO.getTaxAmount());
        contextVariables.put("shippingAmount", orderDTO.getShippingAmount());
        contextVariables.put("finalAmount", orderDTO.getFinalAmount());
        contextVariables.put("currency", orderDTO.getCurrency());
        contextVariables.put("shippingMethod", orderDTO.getShippingMethod());
        contextVariables.put("trackingNumber", orderDTO.getTrackingNumber());
        contextVariables.put("estimatedDelivery", orderDTO.getEstimatedDelivery());
        contextVariables.put("actualDelivery", orderDTO.getActualDelivery());
        contextVariables.put("isGift", orderDTO.getIsGift());
        contextVariables.put("giftMessage", orderDTO.getGiftMessage());
        contextVariables.put("couponCode", orderDTO.getCouponCode());
        contextVariables.put("items", orderDTO.getItems());
        contextVariables.put("addresses", orderDTO.getAddresses());
        contextVariables.put("payments", orderDTO.getPayments());
        contextVariables.put("baseUrl", jHipsterProperties.getMail().getBaseUrl());

        sendEmailFromTemplateWithContext(
            user.getUser(),
            "mail/ecom/order/order-processing",
            Constants.EMAIL_TITLE_ORDER_PROCESSING,
            new Object[] { orderDTO.getOrderNumber() },
            contextVariables
        );
    }

    @Async
    public void sendOrderItemStatusChangeEmail(
        UserProfile user,
        OrderDTO orderDTO,
        OrderItemDTO changedItem,
        String previousStatus,
        String newStatus
    ) {
        if (user == null || user.getUser() == null || user.getUser().getEmail() == null) {
            log.debug("User or email doesn't exist for order item status change email");
            return;
        }

        log.debug(
            "Sending order item status change email to '{}' for order '{}' item '{}'",
            user.getUser().getEmail(),
            orderDTO.getOrderNumber(),
            changedItem.getId()
        );

        Map<String, Object> contextVariables = new java.util.HashMap<>();
        contextVariables.put("orderNumber", orderDTO.getOrderNumber());
        contextVariables.put("orderId", orderDTO.getId());
        contextVariables.put("orderItemId", changedItem.getId());
        contextVariables.put("item", changedItem); // Pass the specific changed item
        contextVariables.put("previousStatus", previousStatus);
        contextVariables.put("newStatus", newStatus);
        contextVariables.put("orderDate", orderDTO.getOrderDate());
        contextVariables.put("status", orderDTO.getStatus());
        contextVariables.put("paymentStatus", orderDTO.getPaymentStatus());
        contextVariables.put("totalAmount", orderDTO.getTotalAmount());
        contextVariables.put("discountAmount", orderDTO.getDiscountAmount());
        contextVariables.put("taxAmount", orderDTO.getTaxAmount());
        contextVariables.put("shippingAmount", orderDTO.getShippingAmount());
        contextVariables.put("finalAmount", orderDTO.getFinalAmount());
        contextVariables.put("currency", orderDTO.getCurrency());
        contextVariables.put("shippingMethod", orderDTO.getShippingMethod());
        contextVariables.put("trackingNumber", orderDTO.getTrackingNumber());
        contextVariables.put("estimatedDelivery", orderDTO.getEstimatedDelivery());
        contextVariables.put("actualDelivery", orderDTO.getActualDelivery());
        contextVariables.put("isGift", orderDTO.getIsGift());
        contextVariables.put("giftMessage", orderDTO.getGiftMessage());
        contextVariables.put("couponCode", orderDTO.getCouponCode());
        contextVariables.put("addresses", orderDTO.getAddresses());
        contextVariables.put("payments", orderDTO.getPayments());
        contextVariables.put("baseUrl", jHipsterProperties.getMail().getBaseUrl());

        sendEmailFromTemplateWithContext(
            user.getUser(),
            Constants.MAIL_TEMPLATE_ORDER_ITEM_STATUS_CHANGE,
            Constants.EMAIL_TITLE_ORDER_ITEM_STATUS_CHANGE,
            new Object[] { orderDTO.getOrderNumber(), changedItem.getId() },
            contextVariables
        );
    }
}
