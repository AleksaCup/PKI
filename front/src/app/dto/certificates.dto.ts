// src/app/dto/certificates.dto.ts
export interface CertificateDTO {
  id: number;
  subject: string;   // npr. "CN=RootCA,O=MyOrg,C=RS"
  type: 'ROOT' | 'INTERMEDIATE' | 'END_ENTITY';
  organization: string;
}
