package rs.ac.uns.ftn.PKI2025.service;

public interface CrlService {
    byte[] generateAndStoreCRL(String issuerSerial);
    byte[] getLatestCRL(String issuerSerial);
}