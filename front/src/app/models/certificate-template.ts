export interface Template {
  id: number;
  name: string;
  issuerSerialNumber: string;
  cnRegex: string;
  sanRegex: string;
  ttlDays: number;
  keyUsage: string[];
  extendedKeyUsage: string[];
}