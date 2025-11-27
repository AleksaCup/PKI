export type CertificateType = 'ROOT' | 'INTERMEDIATE' | 'END_ENTITY';

export interface CertificateDTO {
  id: number;
  serialNumber: string;
  type: CertificateType;
  subjectCN: string;
  issuerCN: string;
  validFrom: string; // ISO
  validTo: string;   // ISO
  organization?: string;
  revoked: boolean;
}

export interface RootIssueRequest {
  cn: string; o?: string; ou?: string; c?: string; e?: string;
  validFrom: string; validTo: string;
  organization?: string; ownerId?: number;
  storageDir?: string; rsaKeySize?: number;
}

export interface ChildIssueRequest {
  type: 'INTERMEDIATE' | 'END_ENTITY';
  issuerSerialNumber: string;
  cn: string; o?: string; ou?: string; c?: string; e?: string;
  validFrom: string; validTo: string;
  organization?: string; ownerId?: number;
  storageDir?: string; rsaKeySize?: number;
  subjectAltNames?: string[]; // samo za END_ENTITY
}

export interface CsrIssueRequest {
  issuerSerialNumber: string;
  csrPem: string;
  validFrom: string;
  validTo: string;
  organization?: string;
  storageDir?: string;
  ownerId?: number;
}
