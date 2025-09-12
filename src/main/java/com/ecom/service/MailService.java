package com.ecom.service;

import com.ecom.config.Constants;
import com.ecom.domain.GiftCard;
import com.ecom.domain.Order;
import com.ecom.domain.ReturnOrder;
import com.ecom.domain.Shipment;
import com.ecom.domain.SupportTicket;
import com.ecom.domain.User;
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

    private static final String USER = "user";
    private static final String BASE_URL = "baseUrl";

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
            langKey = "en";
        }
        Locale locale = Locale.forLanguageTag(langKey);
        Context context = new Context(locale);
        context.setVariable(USER, user);
        context.setVariable(BASE_URL, jHipsterProperties.getMail().getBaseUrl());
        String content = templateEngine.process(templateName, context);
        String subject = messageSource.getMessage(titleKey, null, locale);
        sendEmail(user.getEmail(), subject, content, false, true);
    }

    @Async
    public void sendEmailFromTemplateWithContext(User user, String templateName, String titleKey, Map<String, Object> contextVariables) {
        if (user == null || user.getEmail() == null) {
            log.debug("Email or user doesn't exist");
            return;
        }
        String langKey = "en";
        Locale locale = Locale.forLanguageTag(langKey);
        Context context = new Context(locale);
        context.setVariable(USER, user);
        context.setVariable(BASE_URL, jHipsterProperties.getMail().getBaseUrl());
        String appName = environment.getProperty("APP_NAME", "ShettyMart");
        context.setVariable("appName", appName);
        if (contextVariables != null) {
            for (Map.Entry<String, Object> entry : contextVariables.entrySet()) {
                context.setVariable(entry.getKey(), entry.getValue());
            }
        }
        String content = templateEngine.process(templateName, context);
        String subject = messageSource.getMessage(titleKey, null, locale);
        sendEmail(user.getEmail(), subject, content, false, true);
    }

    @Async
    public void sendActivationEmail(User user) {
        log.debug("Sending activation email to '{}'", user.getEmail());
        sendEmailFromTemplate(user, Constants.EMAIL_ACTIVATION_TEMPLATE, Constants.EMAIL_ACTIVATION_SUBJECT);
    }

    @Async
    public void sendCreationEmail(User user) {
        log.debug("Sending creation email to '{}'", user.getEmail());
        sendEmailFromTemplate(user, Constants.EMAIL_CREATION_TEMPLATE, Constants.EMAIL_CREATION_SUBJECT);
    }

    @Async
    public void sendPasswordResetMail(User user) {
        log.debug("Sending password reset email to '{}'", user.getEmail());
        sendEmailFromTemplate(user, Constants.EMAIL_PASSWORD_RESET_TEMPLATE, Constants.EMAIL_PASSWORD_RESET_SUBJECT);
    }

    @Async
    public void sendWelcomeEmail(User user) {
        log.debug("Sending welcome email to '{}'", user.getEmail());
        sendEmailFromTemplate(user, Constants.EMAIL_WELCOME_TEMPLATE, Constants.EMAIL_WELCOME_SUBJECT);
    }

    @Async
    public void sendOrderConfirmationEmail(User user, Order order) {
        log.debug("Sending order confirmation email to '{}' for order '{}'", user.getEmail(), order.getOrderNumber());
        Map<String, Object> context = Map.of("order", order);
        sendEmailFromTemplateWithContext(
            user,
            Constants.EMAIL_ORDER_CONFIRMATION_TEMPLATE,
            Constants.EMAIL_ORDER_CONFIRMATION_SUBJECT,
            context
        );
    }

    @Async
    public void sendOrderShippedEmail(User user, Order order, Shipment shipment) {
        log.debug("Sending order shipped email to '{}' for order '{}'", user.getEmail(), order.getOrderNumber());
        Map<String, Object> context = Map.of("order", order, "shipment", shipment);
        sendEmailFromTemplateWithContext(user, Constants.EMAIL_ORDER_SHIPPED_TEMPLATE, Constants.EMAIL_ORDER_SHIPPED_SUBJECT, context);
    }

    @Async
    public void sendOrderDeliveredEmail(User user, Order order) {
        log.debug("Sending order delivered email to '{}' for order '{}'", user.getEmail(), order.getOrderNumber());
        Map<String, Object> context = Map.of("order", order);
        sendEmailFromTemplateWithContext(user, Constants.EMAIL_ORDER_DELIVERED_TEMPLATE, Constants.EMAIL_ORDER_DELIVERED_SUBJECT, context);
    }

    @Async
    public void sendOrderCancelledEmail(User user, Order order) {
        log.debug("Sending order cancelled email to '{}' for order '{}'", user.getEmail(), order.getOrderNumber());
        Map<String, Object> context = Map.of("order", order);
        sendEmailFromTemplateWithContext(user, Constants.EMAIL_ORDER_CANCELLED_TEMPLATE, Constants.EMAIL_ORDER_CANCELLED_SUBJECT, context);
    }

    @Async
    public void sendReturnConfirmationEmail(User user, ReturnOrder returnOrder) {
        log.debug("Sending return confirmation email to '{}' for return '{}'", user.getEmail(), returnOrder.getReturnNumber());
        Map<String, Object> context = Map.of("returnOrder", returnOrder);
        sendEmailFromTemplateWithContext(
            user,
            Constants.EMAIL_RETURN_CONFIRMATION_TEMPLATE,
            Constants.EMAIL_RETURN_CONFIRMATION_SUBJECT,
            context
        );
    }

    @Async
    public void sendGiftCardEmail(User user, GiftCard giftCard) {
        log.debug("Sending gift card email to '{}' for gift card '{}'", user.getEmail(), giftCard.getCode());
        Map<String, Object> context = Map.of("giftCard", giftCard);
        sendEmailFromTemplateWithContext(user, Constants.EMAIL_GIFT_CARD_TEMPLATE, Constants.EMAIL_GIFT_CARD_SUBJECT, context);
    }

    @Async
    public void sendNewsletterEmail(User user, Map<String, Object> newsletterData) {
        log.debug("Sending newsletter email to '{}'", user.getEmail());
        sendEmailFromTemplateWithContext(user, Constants.EMAIL_NEWSLETTER_TEMPLATE, Constants.EMAIL_NEWSLETTER_SUBJECT, newsletterData);
    }

    @Async
    public void sendPromotionEmail(User user, Map<String, Object> promotionData) {
        log.debug("Sending promotion email to '{}'", user.getEmail());
        sendEmailFromTemplateWithContext(user, Constants.EMAIL_PROMOTION_TEMPLATE, Constants.EMAIL_PROMOTION_SUBJECT, promotionData);
    }

    @Async
    public void sendSupportResponseEmail(User user, SupportTicket ticket) {
        log.debug("Sending support response email to '{}' for ticket '{}'", user.getEmail(), ticket.getTicketNumber());
        Map<String, Object> context = Map.of("ticket", ticket);
        sendEmailFromTemplateWithContext(
            user,
            Constants.EMAIL_SUPPORT_RESPONSE_TEMPLATE,
            Constants.EMAIL_SUPPORT_RESPONSE_SUBJECT,
            context
        );
    }

    //@Async
    public void sendRegistrationEmail(User user, String otp, String purpose) {
        log.debug("Sending registration verification email to '{}'", user.getEmail());
        Map<String, Object> context = Map.of("otp", otp, "purpose", purpose);
        sendEmailFromTemplateWithContext(user, Constants.EMAIL_REGISTRATION_TEMPLATE, Constants.EMAIL_REGISTRATION_SUBJECT, context);
    }

    @Async
    public void sendEcomActivationEmail(User user) {
        log.debug("Sending ecom activation email to '{}'", user.getEmail());
        sendEmailFromTemplate(user, "mail/ecomUserActivationEmail", "email.activation.title");
    }
}
