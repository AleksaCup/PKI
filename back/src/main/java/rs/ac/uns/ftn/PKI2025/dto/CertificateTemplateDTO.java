package rs.ac.uns.ftn.PKI2025.dto;

import lombok.Data;
import rs.ac.uns.ftn.PKI2025.entity.CertificateTemplate;

import java.util.Arrays;
import java.util.List;

@Data
public class CertificateTemplateDTO {
    private String name;
    private String issuerSerialNumber;

    private String cnRegex;
    private String sanRegex;

    private Integer ttlDays;
    private List<String> keyUsage;
    private List<String> extendedKeyUsage;

    public static CertificateTemplateDTO fromEntity(CertificateTemplate t) {
        CertificateTemplateDTO dto = new CertificateTemplateDTO();
        dto.setName(t.getName());
        dto.setIssuerSerialNumber(t.getIssuerSerialNumber());
        dto.setCnRegex(t.getCnRegex());
        dto.setSanRegex(t.getSanRegex());
        dto.setTtlDays(t.getTtlDays());

        if (t.getKeyUsage() != null && !t.getKeyUsage().isBlank()) {
            dto.setKeyUsage(
                    Arrays.stream(t.getKeyUsage().split(","))
                            .map(String::trim)
                            .filter(s -> !s.isEmpty())
                            .toList()
            );
        }

        if (t.getExtendedKeyUsage() != null && !t.getExtendedKeyUsage().isBlank()) {
            dto.setExtendedKeyUsage(
                    Arrays.stream(t.getExtendedKeyUsage().split(","))
                            .map(String::trim)
                            .filter(s -> !s.isEmpty())
                            .toList()
            );
        }

        return dto;
    }

}


