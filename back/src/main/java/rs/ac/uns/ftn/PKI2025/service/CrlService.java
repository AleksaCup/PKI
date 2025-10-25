// rs.ac.uns.ftn.asd.ProjekaInfBez2025.service.CrlService
package rs.ac.uns.ftn.PKI2025.service;

public interface CrlService {
    byte[] generateAndStoreCRL(String issuerSerial);
    byte[] getLatestCRL(String issuerSerial);
}