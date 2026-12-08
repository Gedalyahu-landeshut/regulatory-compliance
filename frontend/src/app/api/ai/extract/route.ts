import { NextRequest, NextResponse } from "next/server"

/**
 * AI Document Extraction API Route
 *
 * This route proxies requests to the AI service running in the Kubernetes cluster.
 * It solves the CORS and localhost issue by:
 * 1. Running on the server side (not in the browser)
 * 2. Using the internal Kubernetes service URL
 * 3. Forwarding the multipart/form-data request
 */
export async function POST(request: NextRequest) {
  try {
    // Get the AI service URL from environment variable
    // In production, this should be the internal Kubernetes service URL
    const aiServiceUrl = process.env.AI_SERVICE_URL || process.env.NEXT_PUBLIC_AI_SERVICE_URL || "http://localhost:5000"

    // Get the form data from the request
    const formData = await request.formData()

    // Forward the request to the AI service
    const response = await fetch(`${aiServiceUrl}/api/extract`, {
      method: "POST",
      body: formData,
      // Don't set Content-Type header - let fetch handle it for FormData
    })

    // Check if the response is OK
    if (!response.ok) {
      const errorText = await response.text()
      console.error("AI service error:", errorText)
      return NextResponse.json(
        { error: "AI extraction failed", details: errorText },
        { status: response.status }
      )
    }

    // Get the JSON response from the AI service
    const result = await response.json()

    // Return the result
    return NextResponse.json(result)
  } catch (error) {
    console.error("AI extraction proxy error:", error)
    return NextResponse.json(
      {
        error: "Failed to process AI extraction request",
        details: error instanceof Error ? error.message : "Unknown error"
      },
      { status: 500 }
    )
  }
}
