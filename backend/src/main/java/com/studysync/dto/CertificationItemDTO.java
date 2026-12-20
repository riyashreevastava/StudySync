package com.studysync.dto;

public class CertificationItemDTO {
    private String id;
    private String name;
    private String issuer;
    private String date;
    private String credentialId;
    private String credentialUrl;

    public CertificationItemDTO() {}

    public CertificationItemDTO(String id, String name, String issuer, String date, String credentialUrl) {
        this.id = id;
        this.name = name;
        this.issuer = issuer;
        this.date = date;
        this.credentialUrl = credentialUrl;
    }

    public CertificationItemDTO(String id, String name, String issuer, String date, String credentialId, String credentialUrl) {
        this.id = id;
        this.name = name;
        this.issuer = issuer;
        this.date = date;
        this.credentialId = credentialId;
        this.credentialUrl = credentialUrl;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIssuer() {
        return issuer;
    }

    public void setIssuer(String issuer) {
        this.issuer = issuer;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getCredentialId() {
        return credentialId;
    }

    public void setCredentialId(String credentialId) {
        this.credentialId = credentialId;
    }

    public String getCredentialUrl() {
        return credentialUrl;
    }

    public void setCredentialUrl(String credentialUrl) {
        this.credentialUrl = credentialUrl;
    }
}
