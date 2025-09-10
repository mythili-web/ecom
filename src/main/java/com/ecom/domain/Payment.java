package com.ecom.domain;

import com.ecom.domain.enumeration.PaymentStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Type;

/**
 * A Payment.
 */
@Entity
@Table(name = "payment")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "payment")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Payment implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 200)
    @Column(name = "gateway_transaction_id", length = 200, nullable = false, unique = true)
    private String gatewayTransactionId;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "amount", precision = 21, scale = 2, nullable = false)
    private BigDecimal amount;

    @NotNull
    @Size(max = 3)
    @Column(name = "currency", length = 3, nullable = false)
    private String currency;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PaymentStatus status;

    @NotNull
    @Column(name = "payment_date", nullable = false)
    private Instant paymentDate;

    @Lob
    @Type(type = "org.hibernate.type.TextType")
    @Column(name = "gateway_response")
    private String gatewayResponse;

    @Size(max = 500)
    @Column(name = "failure_reason", length = 500)
    private String failureReason;

    @DecimalMin(value = "0")
    @Column(name = "refund_amount", precision = 21, scale = 2)
    private BigDecimal refundAmount;

    @Column(name = "refund_date")
    private Instant refundDate;

    @DecimalMin(value = "0")
    @Column(name = "processing_fee", precision = 21, scale = 2)
    private BigDecimal processingFee;

    @DecimalMin(value = "0")
    @Column(name = "net_amount", precision = 21, scale = 2)
    private BigDecimal netAmount;

    @Size(max = 10)
    @Column(name = "region_code", length = 10)
    private String regionCode;

    @Size(max = 45)
    @Column(name = "customer_ip_address", length = 45)
    private String customerIpAddress;

    @Size(max = 50)
    @Column(name = "device_type", length = 50)
    private String deviceType;

    @Column(name = "payment_metadata")
    private String paymentMetadata;

    @DecimalMin(value = "0")
    @DecimalMax(value = "100")
    @Column(name = "risk_score")
    private Double riskScore;

    @Column(name = "fraud_flags")
    private String fraudFlags;

    @Size(max = 50)
    @Column(name = "verification_level", length = 50)
    private String verificationLevel;

    @NotNull
    @Column(name = "created_date", nullable = false)
    private Instant createdDate;

    @Column(name = "modified_date")
    private Instant modifiedDate;

    @ManyToOne(optional = false)
    @NotNull
    private User createdBy;

    @ManyToOne
    private User modifiedBy;

    @ManyToOne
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
    private Order order;

    @ManyToOne
    @JsonIgnoreProperties(value = { "supportedMethods", "payments", "createdBy", "modifiedBy", "country" }, allowSetters = true)
    private PaymentGateway gateway;

    @ManyToOne
    @JsonIgnoreProperties(
        value = { "regionalMethods", "payments", "createdBy", "modifiedBy", "category", "securityLevel" },
        allowSetters = true
    )
    private PaymentMethodType paymentMethodType;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Payment id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getGatewayTransactionId() {
        return this.gatewayTransactionId;
    }

    public Payment gatewayTransactionId(String gatewayTransactionId) {
        this.setGatewayTransactionId(gatewayTransactionId);
        return this;
    }

    public void setGatewayTransactionId(String gatewayTransactionId) {
        this.gatewayTransactionId = gatewayTransactionId;
    }

    public BigDecimal getAmount() {
        return this.amount;
    }

    public Payment amount(BigDecimal amount) {
        this.setAmount(amount);
        return this;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return this.currency;
    }

    public Payment currency(String currency) {
        this.setCurrency(currency);
        return this;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public PaymentStatus getStatus() {
        return this.status;
    }

    public Payment status(PaymentStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    public Instant getPaymentDate() {
        return this.paymentDate;
    }

    public Payment paymentDate(Instant paymentDate) {
        this.setPaymentDate(paymentDate);
        return this;
    }

    public void setPaymentDate(Instant paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String getGatewayResponse() {
        return this.gatewayResponse;
    }

    public Payment gatewayResponse(String gatewayResponse) {
        this.setGatewayResponse(gatewayResponse);
        return this;
    }

    public void setGatewayResponse(String gatewayResponse) {
        this.gatewayResponse = gatewayResponse;
    }

    public String getFailureReason() {
        return this.failureReason;
    }

    public Payment failureReason(String failureReason) {
        this.setFailureReason(failureReason);
        return this;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    public BigDecimal getRefundAmount() {
        return this.refundAmount;
    }

    public Payment refundAmount(BigDecimal refundAmount) {
        this.setRefundAmount(refundAmount);
        return this;
    }

    public void setRefundAmount(BigDecimal refundAmount) {
        this.refundAmount = refundAmount;
    }

    public Instant getRefundDate() {
        return this.refundDate;
    }

    public Payment refundDate(Instant refundDate) {
        this.setRefundDate(refundDate);
        return this;
    }

    public void setRefundDate(Instant refundDate) {
        this.refundDate = refundDate;
    }

    public BigDecimal getProcessingFee() {
        return this.processingFee;
    }

    public Payment processingFee(BigDecimal processingFee) {
        this.setProcessingFee(processingFee);
        return this;
    }

    public void setProcessingFee(BigDecimal processingFee) {
        this.processingFee = processingFee;
    }

    public BigDecimal getNetAmount() {
        return this.netAmount;
    }

    public Payment netAmount(BigDecimal netAmount) {
        this.setNetAmount(netAmount);
        return this;
    }

    public void setNetAmount(BigDecimal netAmount) {
        this.netAmount = netAmount;
    }

    public String getRegionCode() {
        return this.regionCode;
    }

    public Payment regionCode(String regionCode) {
        this.setRegionCode(regionCode);
        return this;
    }

    public void setRegionCode(String regionCode) {
        this.regionCode = regionCode;
    }

    public String getCustomerIpAddress() {
        return this.customerIpAddress;
    }

    public Payment customerIpAddress(String customerIpAddress) {
        this.setCustomerIpAddress(customerIpAddress);
        return this;
    }

    public void setCustomerIpAddress(String customerIpAddress) {
        this.customerIpAddress = customerIpAddress;
    }

    public String getDeviceType() {
        return this.deviceType;
    }

    public Payment deviceType(String deviceType) {
        this.setDeviceType(deviceType);
        return this;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    public String getPaymentMetadata() {
        return this.paymentMetadata;
    }

    public Payment paymentMetadata(String paymentMetadata) {
        this.setPaymentMetadata(paymentMetadata);
        return this;
    }

    public void setPaymentMetadata(String paymentMetadata) {
        this.paymentMetadata = paymentMetadata;
    }

    public Double getRiskScore() {
        return this.riskScore;
    }

    public Payment riskScore(Double riskScore) {
        this.setRiskScore(riskScore);
        return this;
    }

    public void setRiskScore(Double riskScore) {
        this.riskScore = riskScore;
    }

    public String getFraudFlags() {
        return this.fraudFlags;
    }

    public Payment fraudFlags(String fraudFlags) {
        this.setFraudFlags(fraudFlags);
        return this;
    }

    public void setFraudFlags(String fraudFlags) {
        this.fraudFlags = fraudFlags;
    }

    public String getVerificationLevel() {
        return this.verificationLevel;
    }

    public Payment verificationLevel(String verificationLevel) {
        this.setVerificationLevel(verificationLevel);
        return this;
    }

    public void setVerificationLevel(String verificationLevel) {
        this.verificationLevel = verificationLevel;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public Payment createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public Payment modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public Payment createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public User getModifiedBy() {
        return this.modifiedBy;
    }

    public void setModifiedBy(User user) {
        this.modifiedBy = user;
    }

    public Payment modifiedBy(User user) {
        this.setModifiedBy(user);
        return this;
    }

    public Order getOrder() {
        return this.order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public Payment order(Order order) {
        this.setOrder(order);
        return this;
    }

    public PaymentGateway getGateway() {
        return this.gateway;
    }

    public void setGateway(PaymentGateway paymentGateway) {
        this.gateway = paymentGateway;
    }

    public Payment gateway(PaymentGateway paymentGateway) {
        this.setGateway(paymentGateway);
        return this;
    }

    public PaymentMethodType getPaymentMethodType() {
        return this.paymentMethodType;
    }

    public void setPaymentMethodType(PaymentMethodType paymentMethodType) {
        this.paymentMethodType = paymentMethodType;
    }

    public Payment paymentMethodType(PaymentMethodType paymentMethodType) {
        this.setPaymentMethodType(paymentMethodType);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Payment)) {
            return false;
        }
        return id != null && id.equals(((Payment) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Payment{" +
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
            "}";
    }
}
