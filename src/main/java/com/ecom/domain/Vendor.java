package com.ecom.domain;

import com.ecom.domain.enumeration.BusinessType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Type;

/**
 * A Vendor.
 */
@Entity
@Table(name = "vendor")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "vendor")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Vendor implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 200)
    @Column(name = "name", length = 200, nullable = false)
    private String name;

    @Size(max = 200)
    @Column(name = "company_name", length = 200)
    private String companyName;

    @NotNull
    @Size(max = 255)
    @Column(name = "email", length = 255, nullable = false, unique = true)
    private String email;

    @NotNull
    @Column(name = "phone", nullable = false)
    private String phone;

    @Column(name = "website")
    private String website;

    @Lob
    @Type(type = "org.hibernate.type.TextType")
    @Column(name = "description")
    private String description;

    @Column(name = "logo")
    private String logo;

    @DecimalMin(value = "0")
    @DecimalMax(value = "5")
    @Column(name = "rating")
    private Double rating;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "is_verified")
    private Boolean isVerified;

    @Column(name = "verification_date")
    private Instant verificationDate;

    @DecimalMin(value = "0")
    @DecimalMax(value = "100")
    @Column(name = "commission_rate")
    private Double commissionRate;

    @Enumerated(EnumType.STRING)
    @Column(name = "business_type")
    private BusinessType businessType;

    @Size(max = 50)
    @Column(name = "tax_number", length = 50)
    private String taxNumber;

    @Size(max = 100)
    @Column(name = "business_license", length = 100)
    private String businessLicense;

    @Column(name = "bank_account_details")
    private String bankAccountDetails;

    @Column(name = "joined_date")
    private Instant joinedDate;

    @Column(name = "last_active_date")
    private Instant lastActiveDate;

    @OneToMany(mappedBy = "vendor")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(
        value = {
            "media",
            "variants",
            "attributes",
            "inventories",
            "prices",
            "availabilities",
            "regionalInventories",
            "reviews",
            "cartItems",
            "wishlistItems",
            "supportTickets",
            "createdBy",
            "modifiedBy",
            "category",
            "vendor",
        },
        allowSetters = true
    )
    private Set<Product> products = new HashSet<>();

    @OneToMany(mappedBy = "vendor")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "city", "state", "country", "pincode", "vendor" }, allowSetters = true)
    private Set<VendorAddress> addresses = new HashSet<>();

    @OneToMany(mappedBy = "vendor")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "user", "vendor" }, allowSetters = true)
    private Set<Notification> notifications = new HashSet<>();

    @OneToOne
    @JoinColumn(name = "user_profile_id", unique = true)
    @JsonIgnoreProperties(
        value = {
            "user",
            "addresses",
            "userRoles",
            "orders",
            "carts",
            "wishlists",
            "contactForms",
            "assignedContactForms",
            "processedReturnOrders",
            "searchQueries",
            "otpVerifications",
            "authenticationLogs",
            "notifications",
        },
        allowSetters = true
    )
    private UserProfile userProfile;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Vendor id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public Vendor name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public Vendor companyName(String companyName) {
        this.setCompanyName(companyName);
        return this;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getEmail() {
        return this.email;
    }

    public Vendor email(String email) {
        this.setEmail(email);
        return this;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return this.phone;
    }

    public Vendor phone(String phone) {
        this.setPhone(phone);
        return this;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getWebsite() {
        return this.website;
    }

    public Vendor website(String website) {
        this.setWebsite(website);
        return this;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public String getDescription() {
        return this.description;
    }

    public Vendor description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLogo() {
        return this.logo;
    }

    public Vendor logo(String logo) {
        this.setLogo(logo);
        return this;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }

    public Double getRating() {
        return this.rating;
    }

    public Vendor rating(Double rating) {
        this.setRating(rating);
        return this;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public Vendor isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Boolean getIsVerified() {
        return this.isVerified;
    }

    public Vendor isVerified(Boolean isVerified) {
        this.setIsVerified(isVerified);
        return this;
    }

    public void setIsVerified(Boolean isVerified) {
        this.isVerified = isVerified;
    }

    public Instant getVerificationDate() {
        return this.verificationDate;
    }

    public Vendor verificationDate(Instant verificationDate) {
        this.setVerificationDate(verificationDate);
        return this;
    }

    public void setVerificationDate(Instant verificationDate) {
        this.verificationDate = verificationDate;
    }

    public Double getCommissionRate() {
        return this.commissionRate;
    }

    public Vendor commissionRate(Double commissionRate) {
        this.setCommissionRate(commissionRate);
        return this;
    }

    public void setCommissionRate(Double commissionRate) {
        this.commissionRate = commissionRate;
    }

    public BusinessType getBusinessType() {
        return this.businessType;
    }

    public Vendor businessType(BusinessType businessType) {
        this.setBusinessType(businessType);
        return this;
    }

    public void setBusinessType(BusinessType businessType) {
        this.businessType = businessType;
    }

    public String getTaxNumber() {
        return this.taxNumber;
    }

    public Vendor taxNumber(String taxNumber) {
        this.setTaxNumber(taxNumber);
        return this;
    }

    public void setTaxNumber(String taxNumber) {
        this.taxNumber = taxNumber;
    }

    public String getBusinessLicense() {
        return this.businessLicense;
    }

    public Vendor businessLicense(String businessLicense) {
        this.setBusinessLicense(businessLicense);
        return this;
    }

    public void setBusinessLicense(String businessLicense) {
        this.businessLicense = businessLicense;
    }

    public String getBankAccountDetails() {
        return this.bankAccountDetails;
    }

    public Vendor bankAccountDetails(String bankAccountDetails) {
        this.setBankAccountDetails(bankAccountDetails);
        return this;
    }

    public void setBankAccountDetails(String bankAccountDetails) {
        this.bankAccountDetails = bankAccountDetails;
    }

    public Instant getJoinedDate() {
        return this.joinedDate;
    }

    public Vendor joinedDate(Instant joinedDate) {
        this.setJoinedDate(joinedDate);
        return this;
    }

    public void setJoinedDate(Instant joinedDate) {
        this.joinedDate = joinedDate;
    }

    public Instant getLastActiveDate() {
        return this.lastActiveDate;
    }

    public Vendor lastActiveDate(Instant lastActiveDate) {
        this.setLastActiveDate(lastActiveDate);
        return this;
    }

    public void setLastActiveDate(Instant lastActiveDate) {
        this.lastActiveDate = lastActiveDate;
    }

    public UserProfile getUserProfile() {
        return this.userProfile;
    }

    public void setUserProfile(UserProfile userProfile) {
        this.userProfile = userProfile;
    }

    public Vendor userProfile(UserProfile userProfile) {
        this.setUserProfile(userProfile);
        return this;
    }

    public Set<Product> getProducts() {
        return this.products;
    }

    public void setProducts(Set<Product> products) {
        if (this.products != null) {
            this.products.forEach(i -> i.setVendor(null));
        }
        if (products != null) {
            products.forEach(i -> i.setVendor(this));
        }
        this.products = products;
    }

    public Vendor products(Set<Product> products) {
        this.setProducts(products);
        return this;
    }

    public Vendor addProducts(Product product) {
        this.products.add(product);
        product.setVendor(this);
        return this;
    }

    public Vendor removeProducts(Product product) {
        this.products.remove(product);
        product.setVendor(null);
        return this;
    }

    public Set<VendorAddress> getAddresses() {
        return this.addresses;
    }

    public void setAddresses(Set<VendorAddress> vendorAddresses) {
        if (this.addresses != null) {
            this.addresses.forEach(i -> i.setVendor(null));
        }
        if (vendorAddresses != null) {
            vendorAddresses.forEach(i -> i.setVendor(this));
        }
        this.addresses = vendorAddresses;
    }

    public Vendor addresses(Set<VendorAddress> vendorAddresses) {
        this.setAddresses(vendorAddresses);
        return this;
    }

    public Vendor addAddresses(VendorAddress vendorAddress) {
        this.addresses.add(vendorAddress);
        vendorAddress.setVendor(this);
        return this;
    }

    public Vendor removeAddresses(VendorAddress vendorAddress) {
        this.addresses.remove(vendorAddress);
        vendorAddress.setVendor(null);
        return this;
    }

    public Set<Notification> getNotifications() {
        return this.notifications;
    }

    public void setNotifications(Set<Notification> notifications) {
        if (this.notifications != null) {
            this.notifications.forEach(i -> i.setVendor(null));
        }
        if (notifications != null) {
            notifications.forEach(i -> i.setVendor(this));
        }
        this.notifications = notifications;
    }

    public Vendor notifications(Set<Notification> notifications) {
        this.setNotifications(notifications);
        return this;
    }

    public Vendor addNotifications(Notification notification) {
        this.notifications.add(notification);
        notification.setVendor(this);
        return this;
    }

    public Vendor removeNotifications(Notification notification) {
        this.notifications.remove(notification);
        notification.setVendor(null);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Vendor)) {
            return false;
        }
        return id != null && id.equals(((Vendor) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Vendor{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", companyName='" + getCompanyName() + "'" +
            ", email='" + getEmail() + "'" +
            ", phone='" + getPhone() + "'" +
            ", website='" + getWebsite() + "'" +
            ", description='" + getDescription() + "'" +
            ", logo='" + getLogo() + "'" +
            ", rating=" + getRating() +
            ", isActive='" + getIsActive() + "'" +
            ", isVerified='" + getIsVerified() + "'" +
            ", verificationDate='" + getVerificationDate() + "'" +
            ", commissionRate=" + getCommissionRate() +
            ", businessType='" + getBusinessType() + "'" +
            ", taxNumber='" + getTaxNumber() + "'" +
            ", businessLicense='" + getBusinessLicense() + "'" +
            ", bankAccountDetails='" + getBankAccountDetails() + "'" +
            ", joinedDate='" + getJoinedDate() + "'" +
            ", lastActiveDate='" + getLastActiveDate() + "'" +
            "}";
    }
}
