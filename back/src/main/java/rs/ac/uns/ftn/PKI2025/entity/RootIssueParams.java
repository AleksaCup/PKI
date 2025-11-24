package rs.ac.uns.ftn.PKI2025.entity;

import rs.ac.uns.ftn.PKI2025.dto.RootIssueRequestDTO;

import java.time.LocalDateTime;

public class RootIssueParams {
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

    public static RootIssueParams fromDto(RootIssueRequestDTO dto) {
        RootIssueParams p = new RootIssueParams();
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
        return p;
    }

}
