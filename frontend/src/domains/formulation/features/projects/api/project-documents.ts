// src/domains/formulation/features/projects/api/project-documents.ts
//
// Project attachments (MP-729) — `/v1/projects/{projectId}/documents`.
// One project holds any number of files. Each file carries only its name, size,
// type, uploader and upload date (no document type, language or dates).

import apiClient from "@/shared/lib/api-client"
import type { PaginatedResponse } from "@/shared/types"
import type { ProjectAttachment } from "../types"

interface ProjectDocumentResponseDto {
  id: string
  fileName: string
  fileSize: number
  mimeType: string
  uploadedBy: string | null
  uploadedAt: string | null
}

function toAttachment(dto: ProjectDocumentResponseDto): ProjectAttachment {
  return {
    id: dto.id,
    fileName: dto.fileName,
    fileSize: dto.fileSize,
    mimeType: dto.mimeType,
    uploadedBy: dto.uploadedBy,
    uploadedAt: dto.uploadedAt,
  }
}

export interface ProjectAttachmentPage {
  attachments: ProjectAttachment[]
  totalElements: number
  totalPages: number
}

/** A page of the project's files, newest first. */
export async function listProjectDocuments(
  projectId: string,
  page: number,
  size: number,
): Promise<ProjectAttachmentPage> {
  const response = await apiClient.get<PaginatedResponse<ProjectDocumentResponseDto>>(
    `/v1/projects/${projectId}/documents`,
    { params: { page, size, sort: "createdDate,desc" } },
  )
  return {
    attachments: response.data.content.map(toAttachment),
    totalElements: response.data.page.totalElements,
    totalPages: response.data.page.totalPages,
  }
}

/** Uploads one file (multipart field `file`). */
export async function uploadProjectDocument(
  projectId: string,
  file: File,
): Promise<ProjectAttachment> {
  const formData = new FormData()
  formData.append("file", file)
  const response = await apiClient.post<ProjectDocumentResponseDto>(
    `/v1/projects/${projectId}/documents`,
    formData,
    {
      headers: { "Content-Type": "multipart/form-data" },
      // A file can be up to 25 MB; the client default (30 s) is too short on a slow link.
      timeout: 120_000,
    },
  )
  return toAttachment(response.data)
}

/** The stored file's content. */
export async function downloadProjectDocument(
  projectId: string,
  documentId: string,
): Promise<Blob> {
  const response = await apiClient.get<Blob>(
    `/v1/projects/${projectId}/documents/${documentId}/download`,
    { responseType: "blob" },
  )
  return response.data
}

/** Deletes the file and its stored content. */
export async function deleteProjectDocument(projectId: string, documentId: string): Promise<void> {
  await apiClient.delete(`/v1/projects/${projectId}/documents/${documentId}`)
}
