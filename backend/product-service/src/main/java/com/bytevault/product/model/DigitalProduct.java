package com.bytevault.product.model;

public class DigitalProduct {
    private String id;
    private String title;
    private String category;
    private Double price;
    private String fileSize;
    private String format;
    private String version;
    private String checksum;
    private String licenseType;
    private String author;

    public DigitalProduct() {}

    public DigitalProduct(String id, String title, String category, Double price, String fileSize, String format, String version, String checksum, String licenseType, String author) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.price = price;
        this.fileSize = fileSize;
        this.format = format;
        this.version = version;
        this.checksum = checksum;
        this.licenseType = licenseType;
        this.author = author;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public String getFileSize() { return fileSize; }
    public void setFileSize(String fileSize) { this.fileSize = fileSize; }

    public String getFormat() { return format; }
    public void setFormat(String format) { this.format = format; }

    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }

    public String getChecksum() { return checksum; }
    public void setChecksum(String checksum) { this.checksum = checksum; }

    public String getLicenseType() { return licenseType; }
    public void setLicenseType(String licenseType) { this.licenseType = licenseType; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
}
