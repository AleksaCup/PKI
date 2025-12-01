import { CertificateType } from "../models/certificate-type";

export interface CertificateDTO {
  id: number;
  serialNumber: string;
  type: CertificateType;
  subjectCN: string;
  issuerCN: string;
  validFrom: string; // ISO
  validTo: string;   // ISO
  organization?: string;
  ownerId: number;
  revoked: boolean;
}