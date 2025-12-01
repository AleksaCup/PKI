export interface CsrIssueRequest {
  issuerSerialNumber: string;
  csrPem: string;
  validFrom: string;
  validTo: string;
  organization?: string;
  storageDir?: string;
  ownerId?: number;
}
