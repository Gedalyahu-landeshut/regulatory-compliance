/**
 * API Proxy Route Handler
 *
 * Proxies all /api/v1/* requests to the backend API with proper header forwarding.
 * The backend handles all error formatting (RFC 7807 ProblemDetail) - we just forward responses.
 */

import { NextRequest } from "next/server"

const API_URL = process.env.API_URL || process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080"

async function proxyRequest(request: NextRequest, path: string) {
  const url = new URL(request.url)
  const targetUrl = `${API_URL}/v1/${path}${url.search}`

  // Forward important headers
  const headers: HeadersInit = {}

  const authHeader = request.headers.get("authorization")
  if (authHeader) {
    headers["Authorization"] = authHeader
  }

  const acceptHeader = request.headers.get("accept")
  if (acceptHeader) {
    headers["Accept"] = acceptHeader
  }

  // Only set Content-Type for requests that have a body
  const hasBody = ["POST", "PUT", "PATCH"].includes(request.method)
  if (hasBody) {
    headers["Content-Type"] = request.headers.get("content-type") || "application/json"
  }

  // Build fetch options
  const fetchOptions: RequestInit = {
    method: request.method,
    headers,
  }

  // Include body for methods that support it — use arrayBuffer to preserve binary data (e.g. file uploads)
  if (hasBody) {
    const body = await request.arrayBuffer()
    if (body.byteLength > 0) {
      fetchOptions.body = body
    }
  }

  try {
    // Forward request to backend
    const response = await fetch(targetUrl, fetchOptions)

    // Forward response headers
    const responseHeaders = new Headers()
    response.headers.forEach((value, key) => {
      const skip = ["transfer-encoding", "connection", "keep-alive", "content-encoding"]
      if (!skip.includes(key.toLowerCase())) {
        responseHeaders.set(key, value)
      }
    })

    // 204/205 carry no body — return immediately without reading the stream
    if (response.status === 204 || response.status === 205) {
      return new Response(null, {
        status: response.status,
        statusText: response.statusText,
        headers: responseHeaders,
      })
    }

    // Get the response body as ArrayBuffer to preserve it exactly
    const responseBuffer = await response.arrayBuffer()

    // Return response with same status, headers, and body
    return new Response(responseBuffer, {
      status: response.status,
      statusText: response.statusText,
      headers: responseHeaders,
    })
  } catch (error) {
    console.error("[API Proxy] Connection failed:", error)
    // Return proper ProblemDetail format for connection errors
    return Response.json(
      {
        type: "https://api.example.invalid/problems/connection-error",
        title: "Connection Error",
        status: 502,
        detail: "Unable to connect to backend API",
      },
      { status: 502, headers: { "Content-Type": "application/problem+json" } }
    )
  }
}

export async function GET(
  request: NextRequest,
  { params }: { params: Promise<{ path: string[] }> }
) {
  const { path } = await params
  return proxyRequest(request, path.join("/"))
}

export async function POST(
  request: NextRequest,
  { params }: { params: Promise<{ path: string[] }> }
) {
  const { path } = await params
  return proxyRequest(request, path.join("/"))
}

export async function PUT(
  request: NextRequest,
  { params }: { params: Promise<{ path: string[] }> }
) {
  const { path } = await params
  return proxyRequest(request, path.join("/"))
}

export async function PATCH(
  request: NextRequest,
  { params }: { params: Promise<{ path: string[] }> }
) {
  const { path } = await params
  return proxyRequest(request, path.join("/"))
}

export async function DELETE(
  request: NextRequest,
  { params }: { params: Promise<{ path: string[] }> }
) {
  const { path } = await params
  return proxyRequest(request, path.join("/"))
}
