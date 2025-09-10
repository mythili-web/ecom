package com.ecom.service.criteria;

import com.ecom.domain.enumeration.BusinessType;
import java.io.Serializable;
import java.util.Objects;
import org.springdoc.api.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.ecom.domain.Vendor} entity. This class is used
 * in {@link com.ecom.web.rest.VendorResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /vendors?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class VendorCriteria implements Serializable, Criteria {

    /**
     * Class for filtering BusinessType
     */
    public static class BusinessTypeFilter extends Filter<BusinessType> {

        public BusinessTypeFilter() {}

        public BusinessTypeFilter(BusinessTypeFilter filter) {
            super(filter);
        }

        @Override
        public BusinessTypeFilter copy() {
            return new BusinessTypeFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter name;

    private StringFilter companyName;

    private StringFilter email;

    private StringFilter phone;

    private StringFilter website;

    private StringFilter logo;

    private DoubleFilter rating;

    private BooleanFilter isActive;

    private BooleanFilter isVerified;

    private InstantFilter verificationDate;

    private DoubleFilter commissionRate;

    private BusinessTypeFilter businessType;

    private StringFilter taxNumber;

    private StringFilter businessLicense;

    private StringFilter bankAccountDetails;

    private InstantFilter joinedDate;

    private InstantFilter lastActiveDate;

    private LongFilter productsId;

    private LongFilter addressesId;

    private LongFilter notificationsId;

    private Boolean distinct;

    public VendorCriteria() {}

    public VendorCriteria(VendorCriteria other) {
        this.id = other.id == null ? null : other.id.copy();
        this.name = other.name == null ? null : other.name.copy();
        this.companyName = other.companyName == null ? null : other.companyName.copy();
        this.email = other.email == null ? null : other.email.copy();
        this.phone = other.phone == null ? null : other.phone.copy();
        this.website = other.website == null ? null : other.website.copy();
        this.logo = other.logo == null ? null : other.logo.copy();
        this.rating = other.rating == null ? null : other.rating.copy();
        this.isActive = other.isActive == null ? null : other.isActive.copy();
        this.isVerified = other.isVerified == null ? null : other.isVerified.copy();
        this.verificationDate = other.verificationDate == null ? null : other.verificationDate.copy();
        this.commissionRate = other.commissionRate == null ? null : other.commissionRate.copy();
        this.businessType = other.businessType == null ? null : other.businessType.copy();
        this.taxNumber = other.taxNumber == null ? null : other.taxNumber.copy();
        this.businessLicense = other.businessLicense == null ? null : other.businessLicense.copy();
        this.bankAccountDetails = other.bankAccountDetails == null ? null : other.bankAccountDetails.copy();
        this.joinedDate = other.joinedDate == null ? null : other.joinedDate.copy();
        this.lastActiveDate = other.lastActiveDate == null ? null : other.lastActiveDate.copy();
        this.productsId = other.productsId == null ? null : other.productsId.copy();
        this.addressesId = other.addressesId == null ? null : other.addressesId.copy();
        this.notificationsId = other.notificationsId == null ? null : other.notificationsId.copy();
        this.distinct = other.distinct;
    }

    @Override
    public VendorCriteria copy() {
        return new VendorCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public LongFilter id() {
        if (id == null) {
            id = new LongFilter();
        }
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public StringFilter getName() {
        return name;
    }

    public StringFilter name() {
        if (name == null) {
            name = new StringFilter();
        }
        return name;
    }

    public void setName(StringFilter name) {
        this.name = name;
    }

    public StringFilter getCompanyName() {
        return companyName;
    }

    public StringFilter companyName() {
        if (companyName == null) {
            companyName = new StringFilter();
        }
        return companyName;
    }

    public void setCompanyName(StringFilter companyName) {
        this.companyName = companyName;
    }

    public StringFilter getEmail() {
        return email;
    }

    public StringFilter email() {
        if (email == null) {
            email = new StringFilter();
        }
        return email;
    }

    public void setEmail(StringFilter email) {
        this.email = email;
    }

    public StringFilter getPhone() {
        return phone;
    }

    public StringFilter phone() {
        if (phone == null) {
            phone = new StringFilter();
        }
        return phone;
    }

    public void setPhone(StringFilter phone) {
        this.phone = phone;
    }

    public StringFilter getWebsite() {
        return website;
    }

    public StringFilter website() {
        if (website == null) {
            website = new StringFilter();
        }
        return website;
    }

    public void setWebsite(StringFilter website) {
        this.website = website;
    }

    public StringFilter getLogo() {
        return logo;
    }

    public StringFilter logo() {
        if (logo == null) {
            logo = new StringFilter();
        }
        return logo;
    }

    public void setLogo(StringFilter logo) {
        this.logo = logo;
    }

    public DoubleFilter getRating() {
        return rating;
    }

    public DoubleFilter rating() {
        if (rating == null) {
            rating = new DoubleFilter();
        }
        return rating;
    }

    public void setRating(DoubleFilter rating) {
        this.rating = rating;
    }

    public BooleanFilter getIsActive() {
        return isActive;
    }

    public BooleanFilter isActive() {
        if (isActive == null) {
            isActive = new BooleanFilter();
        }
        return isActive;
    }

    public void setIsActive(BooleanFilter isActive) {
        this.isActive = isActive;
    }

    public BooleanFilter getIsVerified() {
        return isVerified;
    }

    public BooleanFilter isVerified() {
        if (isVerified == null) {
            isVerified = new BooleanFilter();
        }
        return isVerified;
    }

    public void setIsVerified(BooleanFilter isVerified) {
        this.isVerified = isVerified;
    }

    public InstantFilter getVerificationDate() {
        return verificationDate;
    }

    public InstantFilter verificationDate() {
        if (verificationDate == null) {
            verificationDate = new InstantFilter();
        }
        return verificationDate;
    }

    public void setVerificationDate(InstantFilter verificationDate) {
        this.verificationDate = verificationDate;
    }

    public DoubleFilter getCommissionRate() {
        return commissionRate;
    }

    public DoubleFilter commissionRate() {
        if (commissionRate == null) {
            commissionRate = new DoubleFilter();
        }
        return commissionRate;
    }

    public void setCommissionRate(DoubleFilter commissionRate) {
        this.commissionRate = commissionRate;
    }

    public BusinessTypeFilter getBusinessType() {
        return businessType;
    }

    public BusinessTypeFilter businessType() {
        if (businessType == null) {
            businessType = new BusinessTypeFilter();
        }
        return businessType;
    }

    public void setBusinessType(BusinessTypeFilter businessType) {
        this.businessType = businessType;
    }

    public StringFilter getTaxNumber() {
        return taxNumber;
    }

    public StringFilter taxNumber() {
        if (taxNumber == null) {
            taxNumber = new StringFilter();
        }
        return taxNumber;
    }

    public void setTaxNumber(StringFilter taxNumber) {
        this.taxNumber = taxNumber;
    }

    public StringFilter getBusinessLicense() {
        return businessLicense;
    }

    public StringFilter businessLicense() {
        if (businessLicense == null) {
            businessLicense = new StringFilter();
        }
        return businessLicense;
    }

    public void setBusinessLicense(StringFilter businessLicense) {
        this.businessLicense = businessLicense;
    }

    public StringFilter getBankAccountDetails() {
        return bankAccountDetails;
    }

    public StringFilter bankAccountDetails() {
        if (bankAccountDetails == null) {
            bankAccountDetails = new StringFilter();
        }
        return bankAccountDetails;
    }

    public void setBankAccountDetails(StringFilter bankAccountDetails) {
        this.bankAccountDetails = bankAccountDetails;
    }

    public InstantFilter getJoinedDate() {
        return joinedDate;
    }

    public InstantFilter joinedDate() {
        if (joinedDate == null) {
            joinedDate = new InstantFilter();
        }
        return joinedDate;
    }

    public void setJoinedDate(InstantFilter joinedDate) {
        this.joinedDate = joinedDate;
    }

    public InstantFilter getLastActiveDate() {
        return lastActiveDate;
    }

    public InstantFilter lastActiveDate() {
        if (lastActiveDate == null) {
            lastActiveDate = new InstantFilter();
        }
        return lastActiveDate;
    }

    public void setLastActiveDate(InstantFilter lastActiveDate) {
        this.lastActiveDate = lastActiveDate;
    }

    public LongFilter getProductsId() {
        return productsId;
    }

    public LongFilter productsId() {
        if (productsId == null) {
            productsId = new LongFilter();
        }
        return productsId;
    }

    public void setProductsId(LongFilter productsId) {
        this.productsId = productsId;
    }

    public LongFilter getAddressesId() {
        return addressesId;
    }

    public LongFilter addressesId() {
        if (addressesId == null) {
            addressesId = new LongFilter();
        }
        return addressesId;
    }

    public void setAddressesId(LongFilter addressesId) {
        this.addressesId = addressesId;
    }

    public LongFilter getNotificationsId() {
        return notificationsId;
    }

    public LongFilter notificationsId() {
        if (notificationsId == null) {
            notificationsId = new LongFilter();
        }
        return notificationsId;
    }

    public void setNotificationsId(LongFilter notificationsId) {
        this.notificationsId = notificationsId;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final VendorCriteria that = (VendorCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(name, that.name) &&
            Objects.equals(companyName, that.companyName) &&
            Objects.equals(email, that.email) &&
            Objects.equals(phone, that.phone) &&
            Objects.equals(website, that.website) &&
            Objects.equals(logo, that.logo) &&
            Objects.equals(rating, that.rating) &&
            Objects.equals(isActive, that.isActive) &&
            Objects.equals(isVerified, that.isVerified) &&
            Objects.equals(verificationDate, that.verificationDate) &&
            Objects.equals(commissionRate, that.commissionRate) &&
            Objects.equals(businessType, that.businessType) &&
            Objects.equals(taxNumber, that.taxNumber) &&
            Objects.equals(businessLicense, that.businessLicense) &&
            Objects.equals(bankAccountDetails, that.bankAccountDetails) &&
            Objects.equals(joinedDate, that.joinedDate) &&
            Objects.equals(lastActiveDate, that.lastActiveDate) &&
            Objects.equals(productsId, that.productsId) &&
            Objects.equals(addressesId, that.addressesId) &&
            Objects.equals(notificationsId, that.notificationsId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            name,
            companyName,
            email,
            phone,
            website,
            logo,
            rating,
            isActive,
            isVerified,
            verificationDate,
            commissionRate,
            businessType,
            taxNumber,
            businessLicense,
            bankAccountDetails,
            joinedDate,
            lastActiveDate,
            productsId,
            addressesId,
            notificationsId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "VendorCriteria{" +
            (id != null ? "id=" + id + ", " : "") +
            (name != null ? "name=" + name + ", " : "") +
            (companyName != null ? "companyName=" + companyName + ", " : "") +
            (email != null ? "email=" + email + ", " : "") +
            (phone != null ? "phone=" + phone + ", " : "") +
            (website != null ? "website=" + website + ", " : "") +
            (logo != null ? "logo=" + logo + ", " : "") +
            (rating != null ? "rating=" + rating + ", " : "") +
            (isActive != null ? "isActive=" + isActive + ", " : "") +
            (isVerified != null ? "isVerified=" + isVerified + ", " : "") +
            (verificationDate != null ? "verificationDate=" + verificationDate + ", " : "") +
            (commissionRate != null ? "commissionRate=" + commissionRate + ", " : "") +
            (businessType != null ? "businessType=" + businessType + ", " : "") +
            (taxNumber != null ? "taxNumber=" + taxNumber + ", " : "") +
            (businessLicense != null ? "businessLicense=" + businessLicense + ", " : "") +
            (bankAccountDetails != null ? "bankAccountDetails=" + bankAccountDetails + ", " : "") +
            (joinedDate != null ? "joinedDate=" + joinedDate + ", " : "") +
            (lastActiveDate != null ? "lastActiveDate=" + lastActiveDate + ", " : "") +
            (productsId != null ? "productsId=" + productsId + ", " : "") +
            (addressesId != null ? "addressesId=" + addressesId + ", " : "") +
            (notificationsId != null ? "notificationsId=" + notificationsId + ", " : "") +
            (distinct != null ? "distinct=" + distinct + ", " : "") +
            "}";
    }
}
