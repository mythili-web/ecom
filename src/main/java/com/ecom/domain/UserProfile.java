package com.ecom.domain;

import com.ecom.domain.enumeration.AuthMethod;
import com.ecom.domain.enumeration.Gender;
import com.ecom.domain.enumeration.RegistrationSource;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A UserProfile.
 */
@Entity
@Table(name = "user_profile")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "userprofile")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class UserProfile implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @Size(max = 20)
    @Column(name = "phone_number", length = 20, unique = true)
    private String phoneNumber;

    @Size(max = 255)
    @Column(name = "alternate_email", length = 255)
    private String alternateEmail;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender")
    private Gender gender;

    @Column(name = "profile_picture")
    private String profilePicture;

    @Column(name = "is_email_verified")
    private Boolean isEmailVerified;

    @Column(name = "is_phone_verified")
    private Boolean isPhoneVerified;

    @Column(name = "preferred_language")
    private String preferredLanguage;

    @Column(name = "timezone")
    private String timezone;

    @Column(name = "last_login_at")
    private Instant lastLoginAt;

    @Column(name = "is_active")
    private Boolean isActive;

    @Size(max = 20)
    @Column(name = "primary_role", length = 20)
    private String primaryRole;

    @Enumerated(EnumType.STRING)
    @Column(name = "registration_source")
    private RegistrationSource registrationSource;

    @Enumerated(EnumType.STRING)
    @Column(name = "preferred_auth_method")
    private AuthMethod preferredAuthMethod;

    @Size(max = 3)
    @Column(name = "country_code", length = 3)
    private String countryCode;

    @Size(max = 5)
    @Column(name = "phone_country_code", length = 5)
    private String phoneCountryCode;

    @Size(max = 20)
    @Column(name = "formatted_phone_number", length = 20)
    private String formattedPhoneNumber;

    @Column(name = "phone_verified_at")
    private Instant phoneVerifiedAt;

    @Column(name = "email_verified_at")
    private Instant emailVerifiedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "last_login_method")
    private AuthMethod lastLoginMethod;

    @Min(value = 0)
    @Column(name = "failed_login_attempts")
    private Integer failedLoginAttempts;

    @Column(name = "account_locked_until")
    private Instant accountLockedUntil;

    @Column(name = "two_factor_enabled")
    private Boolean twoFactorEnabled;

    @Size(max = 100)
    @Column(name = "two_factor_secret", length = 100)
    private String twoFactorSecret;

    @Column(name = "backup_codes")
    private String backupCodes;

    @NotNull
    @Column(name = "created_date", nullable = false)
    private Instant createdDate;

    @Column(name = "modified_date")
    private Instant modifiedDate;

    @OneToOne
    @JoinColumn(unique = true)
    private User user;

    @OneToMany(mappedBy = "user")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "city", "state", "country", "pincode", "createdBy", "modifiedBy", "user" }, allowSetters = true)
    private Set<UserAddress> addresses = new HashSet<>();

    @OneToMany(mappedBy = "user")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(
        value = { "createdBy", "modifiedBy", "assignedBy", "suspendedBy", "approvedBy", "revokedBy", "user", "role" },
        allowSetters = true
    )
    private Set<UserRole> userRoles = new HashSet<>();

    @OneToMany(mappedBy = "customer")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(
        value = {
            "items",
            "addresses",
            "payments",
            "returnOrders",
            "adjustments",
            "orderHistories",
            "shipments",
            "deliveryAttempts",
            "supportTickets",
            "customer",
        },
        allowSetters = true
    )
    private Set<Order> orders = new HashSet<>();

    @OneToMany(mappedBy = "user")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "items", "user" }, allowSetters = true)
    private Set<Cart> carts = new HashSet<>();

    @OneToMany(mappedBy = "user")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "items", "user" }, allowSetters = true)
    private Set<Wishlist> wishlists = new HashSet<>();

    @OneToMany(mappedBy = "user")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "user", "vendor" }, allowSetters = true)
    private Set<Notification> notifications = new HashSet<>();

    @OneToMany(mappedBy = "user")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "createdBy", "modifiedBy", "user", "assignedToUser" }, allowSetters = true)
    private Set<ContactForm> contactForms = new HashSet<>();

    @OneToMany(mappedBy = "assignedToUser")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "createdBy", "modifiedBy", "user", "assignedToUser" }, allowSetters = true)
    private Set<ContactForm> assignedContactForms = new HashSet<>();

    @OneToMany(mappedBy = "processedByUser")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "items", "createdBy", "modifiedBy", "order", "processedByUser" }, allowSetters = true)
    private Set<ReturnOrder> processedReturnOrders = new HashSet<>();

    @OneToMany(mappedBy = "user")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "user" }, allowSetters = true)
    private Set<SearchQuery> searchQueries = new HashSet<>();

    @OneToMany(mappedBy = "user")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "country", "createdBy", "modifiedBy", "user" }, allowSetters = true)
    private Set<OtpVerification> otpVerifications = new HashSet<>();

    @OneToMany(mappedBy = "user")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "country", "createdBy", "modifiedBy", "user" }, allowSetters = true)
    private Set<AuthenticationLog> authenticationLogs = new HashSet<>();

    @OneToMany(mappedBy = "purchaser")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "transactions", "designs", "purchaser" }, allowSetters = true)
    private Set<GiftCard> purchasedGiftCards = new HashSet<>();

    @OneToMany(mappedBy = "customer")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(
        value = { "messages", "escalations", "createdBy", "assignedAgent", "assignedTeam", "customer", "product", "order" },
        allowSetters = true
    )
    private Set<SupportTicket> supportTickets = new HashSet<>();

    @OneToMany(mappedBy = "customer")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "messages", "createdBy", "modifiedBy", "customer", "agent" }, allowSetters = true)
    private Set<ChatSession> chatSessions = new HashSet<>();

    @OneToMany(mappedBy = "author")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "createdBy", "author", "reviewer" }, allowSetters = true)
    private Set<KnowledgeBase> authoredKnowledgeBases = new HashSet<>();

    @OneToMany(mappedBy = "reviewer")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "createdBy", "author", "reviewer" }, allowSetters = true)
    private Set<KnowledgeBase> reviewedKnowledgeBases = new HashSet<>();

    @ManyToOne
    @JsonIgnoreProperties(
        value = {
            "states",
            "paymentGateways",
            "regionalPaymentMethods",
            "productPrices",
            "productAvailabilities",
            "shippingMethods",
            "createdBy",
            "modifiedBy",
        },
        allowSetters = true
    )
    private Country country;

    @ManyToOne(optional = false)
    @NotNull
    private User createdBy;

    @ManyToOne
    private User modifiedBy;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public UserProfile id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPhoneNumber() {
        return this.phoneNumber;
    }

    public UserProfile phoneNumber(String phoneNumber) {
        this.setPhoneNumber(phoneNumber);
        return this;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getAlternateEmail() {
        return this.alternateEmail;
    }

    public UserProfile alternateEmail(String alternateEmail) {
        this.setAlternateEmail(alternateEmail);
        return this;
    }

    public void setAlternateEmail(String alternateEmail) {
        this.alternateEmail = alternateEmail;
    }

    public LocalDate getDateOfBirth() {
        return this.dateOfBirth;
    }

    public UserProfile dateOfBirth(LocalDate dateOfBirth) {
        this.setDateOfBirth(dateOfBirth);
        return this;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public Gender getGender() {
        return this.gender;
    }

    public UserProfile gender(Gender gender) {
        this.setGender(gender);
        return this;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public String getProfilePicture() {
        return this.profilePicture;
    }

    public UserProfile profilePicture(String profilePicture) {
        this.setProfilePicture(profilePicture);
        return this;
    }

    public void setProfilePicture(String profilePicture) {
        this.profilePicture = profilePicture;
    }

    public Boolean getIsEmailVerified() {
        return this.isEmailVerified;
    }

    public UserProfile isEmailVerified(Boolean isEmailVerified) {
        this.setIsEmailVerified(isEmailVerified);
        return this;
    }

    public void setIsEmailVerified(Boolean isEmailVerified) {
        this.isEmailVerified = isEmailVerified;
    }

    public Boolean getIsPhoneVerified() {
        return this.isPhoneVerified;
    }

    public UserProfile isPhoneVerified(Boolean isPhoneVerified) {
        this.setIsPhoneVerified(isPhoneVerified);
        return this;
    }

    public void setIsPhoneVerified(Boolean isPhoneVerified) {
        this.isPhoneVerified = isPhoneVerified;
    }

    public String getPreferredLanguage() {
        return this.preferredLanguage;
    }

    public UserProfile preferredLanguage(String preferredLanguage) {
        this.setPreferredLanguage(preferredLanguage);
        return this;
    }

    public void setPreferredLanguage(String preferredLanguage) {
        this.preferredLanguage = preferredLanguage;
    }

    public String getTimezone() {
        return this.timezone;
    }

    public UserProfile timezone(String timezone) {
        this.setTimezone(timezone);
        return this;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public Instant getLastLoginAt() {
        return this.lastLoginAt;
    }

    public UserProfile lastLoginAt(Instant lastLoginAt) {
        this.setLastLoginAt(lastLoginAt);
        return this;
    }

    public void setLastLoginAt(Instant lastLoginAt) {
        this.lastLoginAt = lastLoginAt;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public UserProfile isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public String getPrimaryRole() {
        return this.primaryRole;
    }

    public UserProfile primaryRole(String primaryRole) {
        this.setPrimaryRole(primaryRole);
        return this;
    }

    public void setPrimaryRole(String primaryRole) {
        this.primaryRole = primaryRole;
    }

    public RegistrationSource getRegistrationSource() {
        return this.registrationSource;
    }

    public UserProfile registrationSource(RegistrationSource registrationSource) {
        this.setRegistrationSource(registrationSource);
        return this;
    }

    public void setRegistrationSource(RegistrationSource registrationSource) {
        this.registrationSource = registrationSource;
    }

    public AuthMethod getPreferredAuthMethod() {
        return this.preferredAuthMethod;
    }

    public UserProfile preferredAuthMethod(AuthMethod preferredAuthMethod) {
        this.setPreferredAuthMethod(preferredAuthMethod);
        return this;
    }

    public void setPreferredAuthMethod(AuthMethod preferredAuthMethod) {
        this.preferredAuthMethod = preferredAuthMethod;
    }

    public String getCountryCode() {
        return this.countryCode;
    }

    public UserProfile countryCode(String countryCode) {
        this.setCountryCode(countryCode);
        return this;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public String getPhoneCountryCode() {
        return this.phoneCountryCode;
    }

    public UserProfile phoneCountryCode(String phoneCountryCode) {
        this.setPhoneCountryCode(phoneCountryCode);
        return this;
    }

    public void setPhoneCountryCode(String phoneCountryCode) {
        this.phoneCountryCode = phoneCountryCode;
    }

    public String getFormattedPhoneNumber() {
        return this.formattedPhoneNumber;
    }

    public UserProfile formattedPhoneNumber(String formattedPhoneNumber) {
        this.setFormattedPhoneNumber(formattedPhoneNumber);
        return this;
    }

    public void setFormattedPhoneNumber(String formattedPhoneNumber) {
        this.formattedPhoneNumber = formattedPhoneNumber;
    }

    public Instant getPhoneVerifiedAt() {
        return this.phoneVerifiedAt;
    }

    public UserProfile phoneVerifiedAt(Instant phoneVerifiedAt) {
        this.setPhoneVerifiedAt(phoneVerifiedAt);
        return this;
    }

    public void setPhoneVerifiedAt(Instant phoneVerifiedAt) {
        this.phoneVerifiedAt = phoneVerifiedAt;
    }

    public Instant getEmailVerifiedAt() {
        return this.emailVerifiedAt;
    }

    public UserProfile emailVerifiedAt(Instant emailVerifiedAt) {
        this.setEmailVerifiedAt(emailVerifiedAt);
        return this;
    }

    public void setEmailVerifiedAt(Instant emailVerifiedAt) {
        this.emailVerifiedAt = emailVerifiedAt;
    }

    public AuthMethod getLastLoginMethod() {
        return this.lastLoginMethod;
    }

    public UserProfile lastLoginMethod(AuthMethod lastLoginMethod) {
        this.setLastLoginMethod(lastLoginMethod);
        return this;
    }

    public void setLastLoginMethod(AuthMethod lastLoginMethod) {
        this.lastLoginMethod = lastLoginMethod;
    }

    public Integer getFailedLoginAttempts() {
        return this.failedLoginAttempts;
    }

    public UserProfile failedLoginAttempts(Integer failedLoginAttempts) {
        this.setFailedLoginAttempts(failedLoginAttempts);
        return this;
    }

    public void setFailedLoginAttempts(Integer failedLoginAttempts) {
        this.failedLoginAttempts = failedLoginAttempts;
    }

    public Instant getAccountLockedUntil() {
        return this.accountLockedUntil;
    }

    public UserProfile accountLockedUntil(Instant accountLockedUntil) {
        this.setAccountLockedUntil(accountLockedUntil);
        return this;
    }

    public void setAccountLockedUntil(Instant accountLockedUntil) {
        this.accountLockedUntil = accountLockedUntil;
    }

    public Boolean getTwoFactorEnabled() {
        return this.twoFactorEnabled;
    }

    public UserProfile twoFactorEnabled(Boolean twoFactorEnabled) {
        this.setTwoFactorEnabled(twoFactorEnabled);
        return this;
    }

    public void setTwoFactorEnabled(Boolean twoFactorEnabled) {
        this.twoFactorEnabled = twoFactorEnabled;
    }

    public String getTwoFactorSecret() {
        return this.twoFactorSecret;
    }

    public UserProfile twoFactorSecret(String twoFactorSecret) {
        this.setTwoFactorSecret(twoFactorSecret);
        return this;
    }

    public void setTwoFactorSecret(String twoFactorSecret) {
        this.twoFactorSecret = twoFactorSecret;
    }

    public String getBackupCodes() {
        return this.backupCodes;
    }

    public UserProfile backupCodes(String backupCodes) {
        this.setBackupCodes(backupCodes);
        return this;
    }

    public void setBackupCodes(String backupCodes) {
        this.backupCodes = backupCodes;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public UserProfile createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public UserProfile modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public User getUser() {
        return this.user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public UserProfile user(User user) {
        this.setUser(user);
        return this;
    }

    public Set<UserAddress> getAddresses() {
        return this.addresses;
    }

    public void setAddresses(Set<UserAddress> userAddresses) {
        if (this.addresses != null) {
            this.addresses.forEach(i -> i.setUser(null));
        }
        if (userAddresses != null) {
            userAddresses.forEach(i -> i.setUser(this));
        }
        this.addresses = userAddresses;
    }

    public UserProfile addresses(Set<UserAddress> userAddresses) {
        this.setAddresses(userAddresses);
        return this;
    }

    public UserProfile addAddresses(UserAddress userAddress) {
        this.addresses.add(userAddress);
        userAddress.setUser(this);
        return this;
    }

    public UserProfile removeAddresses(UserAddress userAddress) {
        this.addresses.remove(userAddress);
        userAddress.setUser(null);
        return this;
    }

    public Set<UserRole> getUserRoles() {
        return this.userRoles;
    }

    public void setUserRoles(Set<UserRole> userRoles) {
        if (this.userRoles != null) {
            this.userRoles.forEach(i -> i.setUser(null));
        }
        if (userRoles != null) {
            userRoles.forEach(i -> i.setUser(this));
        }
        this.userRoles = userRoles;
    }

    public UserProfile userRoles(Set<UserRole> userRoles) {
        this.setUserRoles(userRoles);
        return this;
    }

    public UserProfile addUserRoles(UserRole userRole) {
        this.userRoles.add(userRole);
        userRole.setUser(this);
        return this;
    }

    public UserProfile removeUserRoles(UserRole userRole) {
        this.userRoles.remove(userRole);
        userRole.setUser(null);
        return this;
    }

    public Set<Order> getOrders() {
        return this.orders;
    }

    public void setOrders(Set<Order> orders) {
        if (this.orders != null) {
            this.orders.forEach(i -> i.setCustomer(null));
        }
        if (orders != null) {
            orders.forEach(i -> i.setCustomer(this));
        }
        this.orders = orders;
    }

    public UserProfile orders(Set<Order> orders) {
        this.setOrders(orders);
        return this;
    }

    public UserProfile addOrders(Order order) {
        this.orders.add(order);
        order.setCustomer(this);
        return this;
    }

    public UserProfile removeOrders(Order order) {
        this.orders.remove(order);
        order.setCustomer(null);
        return this;
    }

    public Set<Cart> getCarts() {
        return this.carts;
    }

    public void setCarts(Set<Cart> carts) {
        if (this.carts != null) {
            this.carts.forEach(i -> i.setUser(null));
        }
        if (carts != null) {
            carts.forEach(i -> i.setUser(this));
        }
        this.carts = carts;
    }

    public UserProfile carts(Set<Cart> carts) {
        this.setCarts(carts);
        return this;
    }

    public UserProfile addCarts(Cart cart) {
        this.carts.add(cart);
        cart.setUser(this);
        return this;
    }

    public UserProfile removeCarts(Cart cart) {
        this.carts.remove(cart);
        cart.setUser(null);
        return this;
    }

    public Set<Wishlist> getWishlists() {
        return this.wishlists;
    }

    public void setWishlists(Set<Wishlist> wishlists) {
        if (this.wishlists != null) {
            this.wishlists.forEach(i -> i.setUser(null));
        }
        if (wishlists != null) {
            wishlists.forEach(i -> i.setUser(this));
        }
        this.wishlists = wishlists;
    }

    public UserProfile wishlists(Set<Wishlist> wishlists) {
        this.setWishlists(wishlists);
        return this;
    }

    public UserProfile addWishlists(Wishlist wishlist) {
        this.wishlists.add(wishlist);
        wishlist.setUser(this);
        return this;
    }

    public UserProfile removeWishlists(Wishlist wishlist) {
        this.wishlists.remove(wishlist);
        wishlist.setUser(null);
        return this;
    }

    public Set<Notification> getNotifications() {
        return this.notifications;
    }

    public void setNotifications(Set<Notification> notifications) {
        if (this.notifications != null) {
            this.notifications.forEach(i -> i.setUser(null));
        }
        if (notifications != null) {
            notifications.forEach(i -> i.setUser(this));
        }
        this.notifications = notifications;
    }

    public UserProfile notifications(Set<Notification> notifications) {
        this.setNotifications(notifications);
        return this;
    }

    public UserProfile addNotifications(Notification notification) {
        this.notifications.add(notification);
        notification.setUser(this);
        return this;
    }

    public UserProfile removeNotifications(Notification notification) {
        this.notifications.remove(notification);
        notification.setUser(null);
        return this;
    }

    public Set<ContactForm> getContactForms() {
        return this.contactForms;
    }

    public void setContactForms(Set<ContactForm> contactForms) {
        if (this.contactForms != null) {
            this.contactForms.forEach(i -> i.setUser(null));
        }
        if (contactForms != null) {
            contactForms.forEach(i -> i.setUser(this));
        }
        this.contactForms = contactForms;
    }

    public UserProfile contactForms(Set<ContactForm> contactForms) {
        this.setContactForms(contactForms);
        return this;
    }

    public UserProfile addContactForms(ContactForm contactForm) {
        this.contactForms.add(contactForm);
        contactForm.setUser(this);
        return this;
    }

    public UserProfile removeContactForms(ContactForm contactForm) {
        this.contactForms.remove(contactForm);
        contactForm.setUser(null);
        return this;
    }

    public Set<ContactForm> getAssignedContactForms() {
        return this.assignedContactForms;
    }

    public void setAssignedContactForms(Set<ContactForm> contactForms) {
        if (this.assignedContactForms != null) {
            this.assignedContactForms.forEach(i -> i.setAssignedToUser(null));
        }
        if (contactForms != null) {
            contactForms.forEach(i -> i.setAssignedToUser(this));
        }
        this.assignedContactForms = contactForms;
    }

    public UserProfile assignedContactForms(Set<ContactForm> contactForms) {
        this.setAssignedContactForms(contactForms);
        return this;
    }

    public UserProfile addAssignedContactForms(ContactForm contactForm) {
        this.assignedContactForms.add(contactForm);
        contactForm.setAssignedToUser(this);
        return this;
    }

    public UserProfile removeAssignedContactForms(ContactForm contactForm) {
        this.assignedContactForms.remove(contactForm);
        contactForm.setAssignedToUser(null);
        return this;
    }

    public Set<ReturnOrder> getProcessedReturnOrders() {
        return this.processedReturnOrders;
    }

    public void setProcessedReturnOrders(Set<ReturnOrder> returnOrders) {
        if (this.processedReturnOrders != null) {
            this.processedReturnOrders.forEach(i -> i.setProcessedByUser(null));
        }
        if (returnOrders != null) {
            returnOrders.forEach(i -> i.setProcessedByUser(this));
        }
        this.processedReturnOrders = returnOrders;
    }

    public UserProfile processedReturnOrders(Set<ReturnOrder> returnOrders) {
        this.setProcessedReturnOrders(returnOrders);
        return this;
    }

    public UserProfile addProcessedReturnOrders(ReturnOrder returnOrder) {
        this.processedReturnOrders.add(returnOrder);
        returnOrder.setProcessedByUser(this);
        return this;
    }

    public UserProfile removeProcessedReturnOrders(ReturnOrder returnOrder) {
        this.processedReturnOrders.remove(returnOrder);
        returnOrder.setProcessedByUser(null);
        return this;
    }

    public Set<SearchQuery> getSearchQueries() {
        return this.searchQueries;
    }

    public void setSearchQueries(Set<SearchQuery> searchQueries) {
        if (this.searchQueries != null) {
            this.searchQueries.forEach(i -> i.setUser(null));
        }
        if (searchQueries != null) {
            searchQueries.forEach(i -> i.setUser(this));
        }
        this.searchQueries = searchQueries;
    }

    public UserProfile searchQueries(Set<SearchQuery> searchQueries) {
        this.setSearchQueries(searchQueries);
        return this;
    }

    public UserProfile addSearchQueries(SearchQuery searchQuery) {
        this.searchQueries.add(searchQuery);
        searchQuery.setUser(this);
        return this;
    }

    public UserProfile removeSearchQueries(SearchQuery searchQuery) {
        this.searchQueries.remove(searchQuery);
        searchQuery.setUser(null);
        return this;
    }

    public Set<OtpVerification> getOtpVerifications() {
        return this.otpVerifications;
    }

    public void setOtpVerifications(Set<OtpVerification> otpVerifications) {
        if (this.otpVerifications != null) {
            this.otpVerifications.forEach(i -> i.setUser(null));
        }
        if (otpVerifications != null) {
            otpVerifications.forEach(i -> i.setUser(this));
        }
        this.otpVerifications = otpVerifications;
    }

    public UserProfile otpVerifications(Set<OtpVerification> otpVerifications) {
        this.setOtpVerifications(otpVerifications);
        return this;
    }

    public UserProfile addOtpVerifications(OtpVerification otpVerification) {
        this.otpVerifications.add(otpVerification);
        otpVerification.setUser(this);
        return this;
    }

    public UserProfile removeOtpVerifications(OtpVerification otpVerification) {
        this.otpVerifications.remove(otpVerification);
        otpVerification.setUser(null);
        return this;
    }

    public Set<AuthenticationLog> getAuthenticationLogs() {
        return this.authenticationLogs;
    }

    public void setAuthenticationLogs(Set<AuthenticationLog> authenticationLogs) {
        if (this.authenticationLogs != null) {
            this.authenticationLogs.forEach(i -> i.setUser(null));
        }
        if (authenticationLogs != null) {
            authenticationLogs.forEach(i -> i.setUser(this));
        }
        this.authenticationLogs = authenticationLogs;
    }

    public UserProfile authenticationLogs(Set<AuthenticationLog> authenticationLogs) {
        this.setAuthenticationLogs(authenticationLogs);
        return this;
    }

    public UserProfile addAuthenticationLogs(AuthenticationLog authenticationLog) {
        this.authenticationLogs.add(authenticationLog);
        authenticationLog.setUser(this);
        return this;
    }

    public UserProfile removeAuthenticationLogs(AuthenticationLog authenticationLog) {
        this.authenticationLogs.remove(authenticationLog);
        authenticationLog.setUser(null);
        return this;
    }

    public Set<GiftCard> getPurchasedGiftCards() {
        return this.purchasedGiftCards;
    }

    public void setPurchasedGiftCards(Set<GiftCard> giftCards) {
        if (this.purchasedGiftCards != null) {
            this.purchasedGiftCards.forEach(i -> i.setPurchaser(null));
        }
        if (giftCards != null) {
            giftCards.forEach(i -> i.setPurchaser(this));
        }
        this.purchasedGiftCards = giftCards;
    }

    public UserProfile purchasedGiftCards(Set<GiftCard> giftCards) {
        this.setPurchasedGiftCards(giftCards);
        return this;
    }

    public UserProfile addPurchasedGiftCards(GiftCard giftCard) {
        this.purchasedGiftCards.add(giftCard);
        giftCard.setPurchaser(this);
        return this;
    }

    public UserProfile removePurchasedGiftCards(GiftCard giftCard) {
        this.purchasedGiftCards.remove(giftCard);
        giftCard.setPurchaser(null);
        return this;
    }

    public Set<SupportTicket> getSupportTickets() {
        return this.supportTickets;
    }

    public void setSupportTickets(Set<SupportTicket> supportTickets) {
        if (this.supportTickets != null) {
            this.supportTickets.forEach(i -> i.setCustomer(null));
        }
        if (supportTickets != null) {
            supportTickets.forEach(i -> i.setCustomer(this));
        }
        this.supportTickets = supportTickets;
    }

    public UserProfile supportTickets(Set<SupportTicket> supportTickets) {
        this.setSupportTickets(supportTickets);
        return this;
    }

    public UserProfile addSupportTickets(SupportTicket supportTicket) {
        this.supportTickets.add(supportTicket);
        supportTicket.setCustomer(this);
        return this;
    }

    public UserProfile removeSupportTickets(SupportTicket supportTicket) {
        this.supportTickets.remove(supportTicket);
        supportTicket.setCustomer(null);
        return this;
    }

    public Set<ChatSession> getChatSessions() {
        return this.chatSessions;
    }

    public void setChatSessions(Set<ChatSession> chatSessions) {
        if (this.chatSessions != null) {
            this.chatSessions.forEach(i -> i.setCustomer(null));
        }
        if (chatSessions != null) {
            chatSessions.forEach(i -> i.setCustomer(this));
        }
        this.chatSessions = chatSessions;
    }

    public UserProfile chatSessions(Set<ChatSession> chatSessions) {
        this.setChatSessions(chatSessions);
        return this;
    }

    public UserProfile addChatSessions(ChatSession chatSession) {
        this.chatSessions.add(chatSession);
        chatSession.setCustomer(this);
        return this;
    }

    public UserProfile removeChatSessions(ChatSession chatSession) {
        this.chatSessions.remove(chatSession);
        chatSession.setCustomer(null);
        return this;
    }

    public Set<KnowledgeBase> getAuthoredKnowledgeBases() {
        return this.authoredKnowledgeBases;
    }

    public void setAuthoredKnowledgeBases(Set<KnowledgeBase> knowledgeBases) {
        if (this.authoredKnowledgeBases != null) {
            this.authoredKnowledgeBases.forEach(i -> i.setAuthor(null));
        }
        if (knowledgeBases != null) {
            knowledgeBases.forEach(i -> i.setAuthor(this));
        }
        this.authoredKnowledgeBases = knowledgeBases;
    }

    public UserProfile authoredKnowledgeBases(Set<KnowledgeBase> knowledgeBases) {
        this.setAuthoredKnowledgeBases(knowledgeBases);
        return this;
    }

    public UserProfile addAuthoredKnowledgeBase(KnowledgeBase knowledgeBase) {
        this.authoredKnowledgeBases.add(knowledgeBase);
        knowledgeBase.setAuthor(this);
        return this;
    }

    public UserProfile removeAuthoredKnowledgeBase(KnowledgeBase knowledgeBase) {
        this.authoredKnowledgeBases.remove(knowledgeBase);
        knowledgeBase.setAuthor(null);
        return this;
    }

    public Set<KnowledgeBase> getReviewedKnowledgeBases() {
        return this.reviewedKnowledgeBases;
    }

    public void setReviewedKnowledgeBases(Set<KnowledgeBase> knowledgeBases) {
        if (this.reviewedKnowledgeBases != null) {
            this.reviewedKnowledgeBases.forEach(i -> i.setReviewer(null));
        }
        if (knowledgeBases != null) {
            knowledgeBases.forEach(i -> i.setReviewer(this));
        }
        this.reviewedKnowledgeBases = knowledgeBases;
    }

    public UserProfile reviewedKnowledgeBases(Set<KnowledgeBase> knowledgeBases) {
        this.setReviewedKnowledgeBases(knowledgeBases);
        return this;
    }

    public UserProfile addReviewedKnowledgeBase(KnowledgeBase knowledgeBase) {
        this.reviewedKnowledgeBases.add(knowledgeBase);
        knowledgeBase.setReviewer(this);
        return this;
    }

    public UserProfile removeReviewedKnowledgeBase(KnowledgeBase knowledgeBase) {
        this.reviewedKnowledgeBases.remove(knowledgeBase);
        knowledgeBase.setReviewer(null);
        return this;
    }

    public Country getCountry() {
        return this.country;
    }

    public void setCountry(Country country) {
        this.country = country;
    }

    public UserProfile country(Country country) {
        this.setCountry(country);
        return this;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public UserProfile createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public User getModifiedBy() {
        return this.modifiedBy;
    }

    public void setModifiedBy(User user) {
        this.modifiedBy = user;
    }

    public UserProfile modifiedBy(User user) {
        this.setModifiedBy(user);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof UserProfile)) {
            return false;
        }
        return id != null && id.equals(((UserProfile) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "UserProfile{" +
            "id=" + getId() +
            ", phoneNumber='" + getPhoneNumber() + "'" +
            ", alternateEmail='" + getAlternateEmail() + "'" +
            ", dateOfBirth='" + getDateOfBirth() + "'" +
            ", gender='" + getGender() + "'" +
            ", profilePicture='" + getProfilePicture() + "'" +
            ", isEmailVerified='" + getIsEmailVerified() + "'" +
            ", isPhoneVerified='" + getIsPhoneVerified() + "'" +
            ", preferredLanguage='" + getPreferredLanguage() + "'" +
            ", timezone='" + getTimezone() + "'" +
            ", lastLoginAt='" + getLastLoginAt() + "'" +
            ", isActive='" + getIsActive() + "'" +
            ", primaryRole='" + getPrimaryRole() + "'" +
            ", registrationSource='" + getRegistrationSource() + "'" +
            ", preferredAuthMethod='" + getPreferredAuthMethod() + "'" +
            ", countryCode='" + getCountryCode() + "'" +
            ", phoneCountryCode='" + getPhoneCountryCode() + "'" +
            ", formattedPhoneNumber='" + getFormattedPhoneNumber() + "'" +
            ", phoneVerifiedAt='" + getPhoneVerifiedAt() + "'" +
            ", emailVerifiedAt='" + getEmailVerifiedAt() + "'" +
            ", lastLoginMethod='" + getLastLoginMethod() + "'" +
            ", failedLoginAttempts=" + getFailedLoginAttempts() +
            ", accountLockedUntil='" + getAccountLockedUntil() + "'" +
            ", twoFactorEnabled='" + getTwoFactorEnabled() + "'" +
            ", twoFactorSecret='" + getTwoFactorSecret() + "'" +
            ", backupCodes='" + getBackupCodes() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            "}";
    }
}
