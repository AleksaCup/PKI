package rs.ac.uns.ftn.PKI2025.entity;

import rs.ac.uns.ftn.PKI2025.dto.ChildIssueRequestDTO;
import rs.ac.uns.ftn.PKI2025.enums.CertificateType;

import java.time.LocalDateTime;
import java.util.List;

public class ChildIssueParams {
    public String issuerSerialNumber;  // ko potpisuje
    public String cn;
    public String o;
    public String ou;
    public String c;
    public String e;

    public LocalDateTime validFrom;
    public LocalDateTime validTo;

    public String organization;
    public Long ownerId;

    public String storageDir;
    public int rsaKeySize = 3072;

    public boolean isCA; // true za INTERMEDIATE, false za EE
    public List<String> subjectAltNames; // za EE po potrebi

    public Long templateId;

    public static ChildIssueParams fromDto(ChildIssueRequestDTO dto) {
        ChildIssueParams p = new ChildIssueParams();
        p.issuerSerialNumber = dto.getIssuerSerialNumber();
        p.cn = dto.getCn();
        p.o = dto.getO();
        p.ou = dto.getOu();
        p.c = dto.getC();
        p.e = dto.getE();
        p.validFrom = dto.getValidFrom();
        p.validTo = dto.getValidTo();
        p.organization = dto.getOrganization();
        p.ownerId = dto.getOwnerId();
        p.storageDir = dto.getStorageDir();
        p.rsaKeySize = dto.getRsaKeySize() != null ? dto.getRsaKeySize() : 3072;
        p.isCA = CertificateType.valueOf(dto.getType()) == CertificateType.INTERMEDIATE;
        p.subjectAltNames = dto.getSubjectAltNames();
        p.templateId = dto.getTemplateId();
        return p;
    }

}
