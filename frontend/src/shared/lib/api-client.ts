import axios, { AxiosError, InternalAxiosRequestConfig } from "axios"
import { toast } from "sonner"
import { getSession } from "next-auth/react"

// Extend AxiosRequestConfig to support custom suppressToast property
declare module "axios" {
  export interface AxiosRequestConfig {
    suppressToast?: boolean
  }
  export interface InternalAxiosRequestConfig {
    suppressToast?: boolean
  }
}

// RFC 9457 ValidationError for field-level errors
export interface ValidationError {
  detail: string // Human-readable error message (localized)
  pointer: string // JSON Pointer (RFC 6901) to the field (e.g., "#/name", "#/casNumber")
}

// RFC 9457 ProblemDetail standard error format
export interface ProblemDetail {
  type: string
  title: string
  detail: string // User-friendly message to display
  status: number
  instance: string
  timestamp: string
  path: string
  traceId: string
  errors?: ValidationError[] // Field-level validation errors (only for 400 validation failures)
}

// API Error wrapper
export interface ApiError {
  status: number
  message: string
  problemDetail?: Partial<ProblemDetail>
}

// Create axios instance
const apiClient = axios.create({
  baseURL: "/api", // Use Next.js proxy to avoid CORS issues
  headers: {
    "Content-Type": "application/json",
  },
  timeout: 30000, // 30 seconds
})

// Request interceptor - Add authentication token
apiClient.interceptors.request.use(
  async (config: InternalAxiosRequestConfig) => {
    // Get token from next-auth session
    const session = await getSession()
    if (session?.accessToken) {
      config.headers.Authorization = `Bearer ${session.accessToken}`
    }
    // Ensure suppressToast is preserved in the config
    // This is important for the response interceptor to access it
    return config
  },
  (error) => Promise.reject(error)
)

// Response interceptor - Centralized error handling
apiClient.interceptors.response.use(
  (response) => response, // Success - pass through
  (error: AxiosError<ProblemDetail>) => {
    // Check if toast notifications should be suppressed
    const suppressToast = error.config?.suppressToast === true

    // Debug log to verify suppressToast is working
    if (error.response?.status === 404) {
      console.log('[API Client] 404 error:', {
        url: error.config?.url,
        suppressToast,
        configSuppress: error.config?.suppressToast,
      })
    }

    if (error.response) {
      // Server responded with error status
      const status = error.response.status
      // Response data can be ProblemDetail, string, or undefined depending on backend response
      const responseData = error.response.data as ProblemDetail | string | undefined

      // Parse response data into ProblemDetail format
      let problemDetail: Partial<ProblemDetail> | undefined
      if (typeof responseData === "string" && responseData.trim()) {
        try {
          problemDetail = JSON.parse(responseData) as ProblemDetail
        } catch {
          // Not JSON, wrap in detail
          problemDetail = { detail: responseData }
        }
      } else if (responseData && typeof responseData === "object") {
        problemDetail = responseData as ProblemDetail
      }

      // Extract user-friendly message from ProblemDetail (RFC 7807)
      // For validation errors with field-level details, show the first field error
      let message = "An error occurred"
      if (problemDetail?.errors && problemDetail.errors.length > 0) {
        // Show first field validation error
        message = problemDetail.errors[0].detail
      } else if (problemDetail?.detail) {
        message = problemDetail.detail
      } else if (problemDetail?.title) {
        message = problemDetail.title
      }

      // Show toast notification based on status code (unless suppressed)
      if (!suppressToast) {
        switch (status) {
          case 400:
            toast.error("Validation Error", { description: message })
            break
          case 401:
            toast.error("Session Expired", {
              description: "Please sign in again",
              duration: 3000,
            })
            // Redirect to login after showing toast, preserving current URL
            setTimeout(() => {
              const currentUrl = window.location.pathname + window.location.search
              window.location.href = `/api/auth/signin?callbackUrl=${encodeURIComponent(currentUrl)}`
            }, 1000)
            break
          case 403:
            toast.error("Access Denied", {
              description: message || "You need SYSTEM_ADMINISTRATOR role",
            })
            break
          case 404:
            toast.error("Not Found", { description: message })
            break
          case 409:
            toast.error("Conflict", { description: message })
            break
          case 500:
          case 502:
          case 503:
            toast.error("Server Error", {
              description: message || "Please try again later",
            })
            break
          default:
            toast.error("Error", { description: message })
        }
      }

      // Reject with structured error for component handling
      const apiError: ApiError = {
        status,
        message,
        problemDetail,
      }
      return Promise.reject(apiError)
    } else if (error.request) {
      // Request made but no response received
      if (!suppressToast) {
        toast.error("Network Error", {
          description: "Unable to reach server",
        })
      }
      return Promise.reject({
        status: 0,
        message: "Network error",
      })
    } else {
      // Something else happened
      if (!suppressToast) {
        toast.error("Error", { description: error.message })
      }
      return Promise.reject({
        status: 0,
        message: error.message,
      })
    }
  }
)

export default apiClient
