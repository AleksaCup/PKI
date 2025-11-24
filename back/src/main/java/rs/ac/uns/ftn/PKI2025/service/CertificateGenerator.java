package rs.ac.uns.ftn.PKI2025.service;

import rs.ac.uns.ftn.PKI2025.entity.Certificate;
import rs.ac.uns.ftn.PKI2025.entity.ChildIssueParams;
import rs.ac.uns.ftn.PKI2025.entity.CsrIssueParams;
import rs.ac.uns.ftn.PKI2025.entity.RootIssueParams;
import rs.ac.uns.ftn.PKI2025.util.GeneratedCertificate;

public interface CertificateGenerator {

    GeneratedCertificate generateRoot(RootIssueParams params);

    GeneratedCertificate generateIntermediate(ChildIssueParams params, Certificate issuer);

    GeneratedCertificate generateEndEntity(ChildIssueParams params, Certificate issuer);

    GeneratedCertificate generateEndEntityFromCSR(CsrIssueParams params, Certificate issuer);

}


