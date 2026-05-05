import axios from 'axios';

const API_BASE = import.meta.env.VITE_API_BASE_URL as string;
const DEFAULT_BOT_ID = import.meta.env.VITE_DEFAULT_BOT_ID as string;

export type DocumentStatus = 'PENDING' | 'PROCESSING' | 'INDEXED' | 'FAILED';

export interface DocumentResponse {
  documentId: string;
  botId: string;
  url: string | null;
  fileName: string | null;
  contentType: string;
  size: number | null;
  status: DocumentStatus;
  chunkCount: number | null;
  createdAt: string;
}

export interface ScrapabilityCheckResponse {
  scrapable: boolean;
  reason: string;
}

export async function getDocuments(botId = DEFAULT_BOT_ID): Promise<DocumentResponse[]> {
  const { data } = await axios.get<DocumentResponse[]>(
    `${API_BASE}/bots/${botId}/documents`
  );
  return data;
}

export async function submitWebsiteUrl(
  url: string,
  botId = DEFAULT_BOT_ID
): Promise<DocumentResponse> {
  const { data } = await axios.post<DocumentResponse>(
    `${API_BASE}/bots/${botId}/documents/website`,
    null,
    { params: { url }, timeout: 120_000 }
  );
  return data;
}

export async function deleteDocument(
  documentId: string,
  botId = DEFAULT_BOT_ID
): Promise<void> {
  await axios.delete(`${API_BASE}/bots/${botId}/documents/${documentId}`);
}

export async function checkUrlScrapability(
  url: string
): Promise<ScrapabilityCheckResponse> {
  const { data } = await axios.get<ScrapabilityCheckResponse>(
    `${API_BASE}/documents/check-url`,
    { params: { url }, timeout: 8_000 }
  );
  return data;
}

export interface DocumentUploadRequest {
  documentBase64: string;
  documentName: string;
  contentType: string;
}

export async function uploadDocument(
  request: DocumentUploadRequest,
  botId = DEFAULT_BOT_ID
): Promise<DocumentResponse> {
  const { data } = await axios.post<DocumentResponse>(
    `${API_BASE}/bots/${botId}/documents/upload`,
    request,
    { timeout: 120_000 }
  );
  return data;
}

export async function submitGitRepo(
  url: string,
  botId = DEFAULT_BOT_ID
): Promise<DocumentResponse> {
  const { data } = await axios.post<DocumentResponse>(
    `${API_BASE}/bots/${botId}/documents/git`,
    null,
    { params: { url }, timeout: 120_000 }
  );
  return data;
}
