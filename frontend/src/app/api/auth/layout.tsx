/**
 * Auth Layout
 *
 * This layout wraps authentication pages (signin, error).
 * It inherits HTML/body tags and styles from the root layout.
 * No need to re-define HTML structure or import styles.
 */
export default function AuthLayout({
  children,
}: {
  children: React.ReactNode
}) {
  return <>{children}</>
}
