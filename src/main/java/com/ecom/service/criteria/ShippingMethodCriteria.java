package com.ecom.service.criteria;

import com.ecom.domain.enumeration.ServiceLevel;
import java.io.Serializable;
import java.util.Objects;
import org.springdoc.api.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.ecom.domain.ShippingMethod} entity. This class is used
 * in {@link com.ecom.web.rest.ShippingMethodResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /shipping-methods?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ShippingMethodCriteria implements Serializable, Criteria {

    /**
     * Class for filtering ServiceLevel
     */
    public static class ServiceLevelFilter extends Filter<ServiceLevel> {

        public ServiceLevelFilter() {}

        public ServiceLevelFilter(ServiceLevelFilter filter) {
            super(filter);
        }

        @Override
        public ServiceLevelFilter copy() {
            return new ServiceLevelFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter name;

    private StringFilter code;

    private StringFilter description;

    private StringFilter carrier;

    private StringFilter deliveryTime;

    private BooleanFilter trackingRequired;

    private BooleanFilter signatureRequired;

    private BooleanFilter insuranceAvailable;

    private BooleanFilter isActive;

    private IntegerFilter sortOrder;

    private IntegerFilter estimatedMinDays;

    private IntegerFilter estimatedMaxDays;

    private BooleanFilter isDefault;

    private BooleanFilter availableForCod;

    private DoubleFilter maxWeight;

    private StringFilter maxDimensions;

    private ServiceLevelFilter serviceLevel;

    private InstantFilter createdAt;

    private InstantFilter updatedAt;

    private LongFilter ratesId;

    private LongFilter countryId;

    private Boolean distinct;

    public ShippingMethodCriteria() {}

    public ShippingMethodCriteria(ShippingMethodCriteria other) {
        this.id = other.id == null ? null : other.id.copy();
        this.name = other.name == null ? null : other.name.copy();
        this.code = other.code == null ? null : other.code.copy();
        this.description = other.description == null ? null : other.description.copy();
        this.carrier = other.carrier == null ? null : other.carrier.copy();
        this.deliveryTime = other.deliveryTime == null ? null : other.deliveryTime.copy();
        this.trackingRequired = other.trackingRequired == null ? null : other.trackingRequired.copy();
        this.signatureRequired = other.signatureRequired == null ? null : other.signatureRequired.copy();
        this.insuranceAvailable = other.insuranceAvailable == null ? null : other.insuranceAvailable.copy();
        this.isActive = other.isActive == null ? null : other.isActive.copy();
        this.sortOrder = other.sortOrder == null ? null : other.sortOrder.copy();
        this.estimatedMinDays = other.estimatedMinDays == null ? null : other.estimatedMinDays.copy();
        this.estimatedMaxDays = other.estimatedMaxDays == null ? null : other.estimatedMaxDays.copy();
        this.isDefault = other.isDefault == null ? null : other.isDefault.copy();
        this.availableForCod = other.availableForCod == null ? null : other.availableForCod.copy();
        this.maxWeight = other.maxWeight == null ? null : other.maxWeight.copy();
        this.maxDimensions = other.maxDimensions == null ? null : other.maxDimensions.copy();
        this.serviceLevel = other.serviceLevel == null ? null : other.serviceLevel.copy();
        this.createdAt = other.createdAt == null ? null : other.createdAt.copy();
        this.updatedAt = other.updatedAt == null ? null : other.updatedAt.copy();
        this.ratesId = other.ratesId == null ? null : other.ratesId.copy();
        this.countryId = other.countryId == null ? null : other.countryId.copy();
        this.distinct = other.distinct;
    }

    @Override
    public ShippingMethodCriteria copy() {
        return new ShippingMethodCriteria(this);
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

    public StringFilter getCode() {
        return code;
    }

    public StringFilter code() {
        if (code == null) {
            code = new StringFilter();
        }
        return code;
    }

    public void setCode(StringFilter code) {
        this.code = code;
    }

    public StringFilter getDescription() {
        return description;
    }

    public StringFilter description() {
        if (description == null) {
            description = new StringFilter();
        }
        return description;
    }

    public void setDescription(StringFilter description) {
        this.description = description;
    }

    public StringFilter getCarrier() {
        return carrier;
    }

    public StringFilter carrier() {
        if (carrier == null) {
            carrier = new StringFilter();
        }
        return carrier;
    }

    public void setCarrier(StringFilter carrier) {
        this.carrier = carrier;
    }

    public StringFilter getDeliveryTime() {
        return deliveryTime;
    }

    public StringFilter deliveryTime() {
        if (deliveryTime == null) {
            deliveryTime = new StringFilter();
        }
        return deliveryTime;
    }

    public void setDeliveryTime(StringFilter deliveryTime) {
        this.deliveryTime = deliveryTime;
    }

    public BooleanFilter getTrackingRequired() {
        return trackingRequired;
    }

    public BooleanFilter trackingRequired() {
        if (trackingRequired == null) {
            trackingRequired = new BooleanFilter();
        }
        return trackingRequired;
    }

    public void setTrackingRequired(BooleanFilter trackingRequired) {
        this.trackingRequired = trackingRequired;
    }

    public BooleanFilter getSignatureRequired() {
        return signatureRequired;
    }

    public BooleanFilter signatureRequired() {
        if (signatureRequired == null) {
            signatureRequired = new BooleanFilter();
        }
        return signatureRequired;
    }

    public void setSignatureRequired(BooleanFilter signatureRequired) {
        this.signatureRequired = signatureRequired;
    }

    public BooleanFilter getInsuranceAvailable() {
        return insuranceAvailable;
    }

    public BooleanFilter insuranceAvailable() {
        if (insuranceAvailable == null) {
            insuranceAvailable = new BooleanFilter();
        }
        return insuranceAvailable;
    }

    public void setInsuranceAvailable(BooleanFilter insuranceAvailable) {
        this.insuranceAvailable = insuranceAvailable;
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

    public IntegerFilter getSortOrder() {
        return sortOrder;
    }

    public IntegerFilter sortOrder() {
        if (sortOrder == null) {
            sortOrder = new IntegerFilter();
        }
        return sortOrder;
    }

    public void setSortOrder(IntegerFilter sortOrder) {
        this.sortOrder = sortOrder;
    }

    public IntegerFilter getEstimatedMinDays() {
        return estimatedMinDays;
    }

    public IntegerFilter estimatedMinDays() {
        if (estimatedMinDays == null) {
            estimatedMinDays = new IntegerFilter();
        }
        return estimatedMinDays;
    }

    public void setEstimatedMinDays(IntegerFilter estimatedMinDays) {
        this.estimatedMinDays = estimatedMinDays;
    }

    public IntegerFilter getEstimatedMaxDays() {
        return estimatedMaxDays;
    }

    public IntegerFilter estimatedMaxDays() {
        if (estimatedMaxDays == null) {
            estimatedMaxDays = new IntegerFilter();
        }
        return estimatedMaxDays;
    }

    public void setEstimatedMaxDays(IntegerFilter estimatedMaxDays) {
        this.estimatedMaxDays = estimatedMaxDays;
    }

    public BooleanFilter getIsDefault() {
        return isDefault;
    }

    public BooleanFilter isDefault() {
        if (isDefault == null) {
            isDefault = new BooleanFilter();
        }
        return isDefault;
    }

    public void setIsDefault(BooleanFilter isDefault) {
        this.isDefault = isDefault;
    }

    public BooleanFilter getAvailableForCod() {
        return availableForCod;
    }

    public BooleanFilter availableForCod() {
        if (availableForCod == null) {
            availableForCod = new BooleanFilter();
        }
        return availableForCod;
    }

    public void setAvailableForCod(BooleanFilter availableForCod) {
        this.availableForCod = availableForCod;
    }

    public DoubleFilter getMaxWeight() {
        return maxWeight;
    }

    public DoubleFilter maxWeight() {
        if (maxWeight == null) {
            maxWeight = new DoubleFilter();
        }
        return maxWeight;
    }

    public void setMaxWeight(DoubleFilter maxWeight) {
        this.maxWeight = maxWeight;
    }

    public StringFilter getMaxDimensions() {
        return maxDimensions;
    }

    public StringFilter maxDimensions() {
        if (maxDimensions == null) {
            maxDimensions = new StringFilter();
        }
        return maxDimensions;
    }

    public void setMaxDimensions(StringFilter maxDimensions) {
        this.maxDimensions = maxDimensions;
    }

    public ServiceLevelFilter getServiceLevel() {
        return serviceLevel;
    }

    public ServiceLevelFilter serviceLevel() {
        if (serviceLevel == null) {
            serviceLevel = new ServiceLevelFilter();
        }
        return serviceLevel;
    }

    public void setServiceLevel(ServiceLevelFilter serviceLevel) {
        this.serviceLevel = serviceLevel;
    }

    public InstantFilter getCreatedAt() {
        return createdAt;
    }

    public InstantFilter createdAt() {
        if (createdAt == null) {
            createdAt = new InstantFilter();
        }
        return createdAt;
    }

    public void setCreatedAt(InstantFilter createdAt) {
        this.createdAt = createdAt;
    }

    public InstantFilter getUpdatedAt() {
        return updatedAt;
    }

    public InstantFilter updatedAt() {
        if (updatedAt == null) {
            updatedAt = new InstantFilter();
        }
        return updatedAt;
    }

    public void setUpdatedAt(InstantFilter updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LongFilter getRatesId() {
        return ratesId;
    }

    public LongFilter ratesId() {
        if (ratesId == null) {
            ratesId = new LongFilter();
        }
        return ratesId;
    }

    public void setRatesId(LongFilter ratesId) {
        this.ratesId = ratesId;
    }

    public LongFilter getCountryId() {
        return countryId;
    }

    public LongFilter countryId() {
        if (countryId == null) {
            countryId = new LongFilter();
        }
        return countryId;
    }

    public void setCountryId(LongFilter countryId) {
        this.countryId = countryId;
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
        final ShippingMethodCriteria that = (ShippingMethodCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(name, that.name) &&
            Objects.equals(code, that.code) &&
            Objects.equals(description, that.description) &&
            Objects.equals(carrier, that.carrier) &&
            Objects.equals(deliveryTime, that.deliveryTime) &&
            Objects.equals(trackingRequired, that.trackingRequired) &&
            Objects.equals(signatureRequired, that.signatureRequired) &&
            Objects.equals(insuranceAvailable, that.insuranceAvailable) &&
            Objects.equals(isActive, that.isActive) &&
            Objects.equals(sortOrder, that.sortOrder) &&
            Objects.equals(estimatedMinDays, that.estimatedMinDays) &&
            Objects.equals(estimatedMaxDays, that.estimatedMaxDays) &&
            Objects.equals(isDefault, that.isDefault) &&
            Objects.equals(availableForCod, that.availableForCod) &&
            Objects.equals(maxWeight, that.maxWeight) &&
            Objects.equals(maxDimensions, that.maxDimensions) &&
            Objects.equals(serviceLevel, that.serviceLevel) &&
            Objects.equals(createdAt, that.createdAt) &&
            Objects.equals(updatedAt, that.updatedAt) &&
            Objects.equals(ratesId, that.ratesId) &&
            Objects.equals(countryId, that.countryId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            name,
            code,
            description,
            carrier,
            deliveryTime,
            trackingRequired,
            signatureRequired,
            insuranceAvailable,
            isActive,
            sortOrder,
            estimatedMinDays,
            estimatedMaxDays,
            isDefault,
            availableForCod,
            maxWeight,
            maxDimensions,
            serviceLevel,
            createdAt,
            updatedAt,
            ratesId,
            countryId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ShippingMethodCriteria{" +
            (id != null ? "id=" + id + ", " : "") +
            (name != null ? "name=" + name + ", " : "") +
            (code != null ? "code=" + code + ", " : "") +
            (description != null ? "description=" + description + ", " : "") +
            (carrier != null ? "carrier=" + carrier + ", " : "") +
            (deliveryTime != null ? "deliveryTime=" + deliveryTime + ", " : "") +
            (trackingRequired != null ? "trackingRequired=" + trackingRequired + ", " : "") +
            (signatureRequired != null ? "signatureRequired=" + signatureRequired + ", " : "") +
            (insuranceAvailable != null ? "insuranceAvailable=" + insuranceAvailable + ", " : "") +
            (isActive != null ? "isActive=" + isActive + ", " : "") +
            (sortOrder != null ? "sortOrder=" + sortOrder + ", " : "") +
            (estimatedMinDays != null ? "estimatedMinDays=" + estimatedMinDays + ", " : "") +
            (estimatedMaxDays != null ? "estimatedMaxDays=" + estimatedMaxDays + ", " : "") +
            (isDefault != null ? "isDefault=" + isDefault + ", " : "") +
            (availableForCod != null ? "availableForCod=" + availableForCod + ", " : "") +
            (maxWeight != null ? "maxWeight=" + maxWeight + ", " : "") +
            (maxDimensions != null ? "maxDimensions=" + maxDimensions + ", " : "") +
            (serviceLevel != null ? "serviceLevel=" + serviceLevel + ", " : "") +
            (createdAt != null ? "createdAt=" + createdAt + ", " : "") +
            (updatedAt != null ? "updatedAt=" + updatedAt + ", " : "") +
            (ratesId != null ? "ratesId=" + ratesId + ", " : "") +
            (countryId != null ? "countryId=" + countryId + ", " : "") +
            (distinct != null ? "distinct=" + distinct + ", " : "") +
            "}";
    }
}
