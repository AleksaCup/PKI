export interface CreateTemplateDTO {
  name: string;
  issuerSerialNumber: string;
  cnRegex: string;
  sanRegex: string;
  ttlDays: number;
  keyUsage: string[];
  extendedKeyUsage: string[];
}