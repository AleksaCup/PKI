// rs.ac.uns.ftn.asd.ProjekaInfBez2025.entity.RevocationReasonCode
package rs.ac.uns.ftn.PKI2025.entity;

public enum RevocationReasonCode {
    UNSPECIFIED,            // 0
    KEY_COMPROMISE,         // 1
    CA_COMPROMISE,          // 2
    AFFILIATION_CHANGED,    // 3
    SUPERSEDED,             // 4
    CESSATION_OF_OPERATION, // 5
    CERTIFICATE_HOLD,       // 6
    REMOVE_FROM_CRL,        // 8 (not used when revoking; for CRL only)
    PRIVILEGE_WITHDRAWN,    // 9
    AA_COMPROMISE           // 10
}