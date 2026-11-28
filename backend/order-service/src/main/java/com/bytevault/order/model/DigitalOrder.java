package com.bytevault.order.model;

import java.util.Date;

public class DigitalOrder {
    private String orderId;
    private String studentId;
    private String productId;
    private String productTitle;
    private Double price;
    private String licenseKey;
    private String signedDownloadUrl;
    private Date createdAt;
    private Date tokenExpiresAt;
    private String status;

    public DigitalOrder() {}

    public DigitalOrder(String orderId, String studentId, String productId, String productTitle, Double price, String licenseKey, String signedDownloadUrl, Date createdAt, Date tokenExpiresAt, String status) {
        this.orderId = orderId;
        this.studentId = studentId;
        this.productId = productId;
        this.productTitle = productTitle;
        this.price = price;
        this.licenseKey = licenseKey;
        this.signedDownloadUrl = signedDownloadUrl;
        this.createdAt = createdAt;
        this.tokenExpiresAt = tokenExpiresAt;
        this.status = status;
    }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getProductTitle() { return productTitle; }
    public void setProductTitle(String productTitle) { this.productTitle = productTitle; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public String getLicenseKey() { return licenseKey; }
    public void setLicenseKey(String licenseKey) { this.licenseKey = licenseKey; }

    public String getSignedDownloadUrl() { return signedDownloadUrl; }
    public void setSignedDownloadUrl(String signedDownloadUrl) { this.signedDownloadUrl = signedDownloadUrl; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getTokenExpiresAt() { return tokenExpiresAt; }
    public void setTokenExpiresAt(Date tokenExpiresAt) { this.tokenExpiresAt = tokenExpiresAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
