package com.ecom.service.dto;

import com.ecom.domain.enumeration.PaymentStatus;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import javax.persistence.Lob;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.Payment} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PaymentDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 200)
    private String gatewayTransactionId;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal amount;

    @NotNull
    @Size(max = 3)
    private String currency;

    @NotNull
    private PaymentStatus status;

    @NotNull
    private Instant paymentDate;

    @Lob
    private String gatewayResponse;

    @Size(max = 500)
    private String failureReason;

    @DecimalMin(value = "0")
    private BigDecimal refundAmount;

    private Instant refundDate;

    @DecimalMin(value = "0")
    private BigDecimal processingFee;

    @DecimalMin(value = "0")
    private BigDecimal netAmount;

    @Size(max = 10)
    private String regionCode;

    @Size(max = 45)
    private String customerIpAddress;

    @Size(max = 50)
    private String deviceType;

    private String paymentMetadata;

    @DecimalMin(value = "0")
    @DecimalMax(value = "100")
    private Double riskScore;

    private String fraudFlags;

    @Size(max = 50)
    private String verificationLevel;

    @NotNull
    private Instant createdDate;

    private Instant modifiedDate;

    private UserDTO createdBy;

    private UserDTO modifiedBy;

    private OrderDTO order;

    private PaymentGatewayDTO gateway;

    private PaymentMethodTypeDTO paymentMethodType;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getGatewayTransactionId() {
        return gatewayTransactionId;
    }

    public void setGatewayTransactionId(String gatewayTransactionId) {
        this.gatewayTransactionId = gatewayTransactionId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    public Instant getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(Instant paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String getGatewayResponse() {
        return gatewayResponse;
    }

    public void setGatewayResponse(String gatewayResponse) {
        this.gatewayResponse = gatewayResponse;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    public BigDecimal getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(BigDecimal refundAmount) {
        this.refundAmount = refundAmount;
    }

    public Instant getRefundDate() {
        return refundDate;
    }

    public void setRefundDate(Instant refundDate) {
        this.refundDate = refundDate;
    }

    public BigDecimal getProcessingFee() {
        return processingFee;
    }

    public void setProcessingFee(BigDecimal processingFee) {
        this.processingFee = processingFee;
    }

    public BigDecimal getNetAmount() {
        return netAmount;
    }

    public void setNetAmount(BigDecimal netAmount) {
        this.netAmount = netAmount;
    }

    public String getRegionCode() {
        return regionCode;
    }

    public void setRegionCode(String regionCode) {
        this.regionCode = regionCode;
    }

    public String getCustomerIpAddress() {
        return customerIpAddress;
    }

    public void setCustomerIpAddress(String customerIpAddress) {
        this.customerIpAddress = customerIpAddress;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    public String getPaymentMetadata() {
        return paymentMetadata;
    }

    public void setPaymentMetadata(String paymentMetadata) {
        this.paymentMetadata = paymentMetadata;
    }

    public Double getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(Double riskScore) {
        this.riskScore = riskScore;
    }

    public String getFraudFlags() {
        return fraudFlags;
    }

    public void setFraudFlags(String fraudFlags) {
        this.fraudFlags = fraudFlags;
    }

    public String getVerificationLevel() {
        return verificationLevel;
    }

    public void setVerificationLevel(String verificationLevel) {
        this.verificationLevel = verificationLevel;
    }

    public Instant getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getModifiedDate() {
        return modifiedDate;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public UserDTO getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(UserDTO createdBy) {
        this.createdBy = createdBy;
    }

    public UserDTO getModifiedBy() {
        return modifiedBy;
    }

    public void setModifiedBy(UserDTO modifiedBy) {
        this.modifiedBy = modifiedBy;
    }

    public OrderDTO getOrder() {
        return order;
    }

    public void setOrder(OrderDTO order) {
        this.order = order;
    }

    public PaymentGatewayDTO getGateway() {
        return gateway;
    }

    public void setGateway(PaymentGatewayDTO gateway) {
        this.gateway = gateway;
    }

    public PaymentMethodTypeDTO getPaymentMethodType() {
        return paymentMethodType;
    }

    public void setPaymentMethodType(PaymentMethodTypeDTO paymentMethodType) {
        this.paymentMethodType = paymentMethodType;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PaymentDTO)) {
            return false;
        }

        PaymentDTO paymentDTO = (PaymentDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, paymentDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PaymentDTO{" +
            "id=" + getId() +
            ", gatewayTransactionId='" + getGatewayTransactionId() + "'" +
            ", amount=" + getAmount() +
            ", currency='" + getCurrency() + "'" +
            ", status='" + getStatus() + "'" +
            ", paymentDate='" + getPaymentDate() + "'" +
            ", gatewayResponse='" + getGatewayResponse() + "'" +
            ", failureReason='" + getFailureReason() + "'" +
            ", refundAmount=" + getRefundAmount() +
            ", refundDate='" + getRefundDate() + "'" +
            ", processingFee=" + getProcessingFee() +
            ", netAmount=" + getNetAmount() +
            ", regionCode='" + getRegionCode() + "'" +
            ", customerIpAddress='" + getCustomerIpAddress() + "'" +
            ", deviceType='" + getDeviceType() + "'" +
            ", paymentMetadata='" + getPaymentMetadata() + "'" +
            ", riskScore=" + getRiskScore() +
            ", fraudFlags='" + getFraudFlags() + "'" +
            ", verificationLevel='" + getVerificationLevel() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            ", createdBy=" + getCreatedBy() +
            ", modifiedBy=" + getModifiedBy() +
            ", order=" + getOrder() +
            ", gateway=" + getGateway() +
            ", paymentMethodType=" + getPaymentMethodType() +
            "}";
    }
}
