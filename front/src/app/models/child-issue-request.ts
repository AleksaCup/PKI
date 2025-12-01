export interface ChildIssueRequest {
  type: 'INTERMEDIATE' | 'END_ENTITY';
  issuerSerialNumber: string;
  cn: string; o?: string; ou?: string; c?: string; e?: string;
  validFrom: string; validTo: string;
  organization?: string; ownerId?: number;
  storageDir?: string; rsaKeySize?: number;
  subjectAltNames?: string[]; // samo za END_ENTITY
}