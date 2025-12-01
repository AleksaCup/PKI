export interface RootIssueRequest {
  cn: string; o?: string; ou?: string; c?: string; e?: string;
  validFrom: string; validTo: string;
  organization?: string; ownerId?: number;
  storageDir?: string; rsaKeySize?: number;
}