// src/domains/formulation/features/formulas/lib/permissions.ts

/**
 * Roles allowed to use the §4.4 composition-unlock action.
 *
 * Only `SYSTEM_ADMINISTRATOR` is accepted. `POST /v1/formulas/{id}/unlock`
 * enforces the same role on the server, so this list mirrors that rule. It is
 * used only to decide whether the "Unlock composition" button is shown. If a
 * user without the role calls the endpoint anyway, the server returns 403.
 *
 * Temporary: a later ticket will replace this role check, on both sides, with an
 * app-managed "Unlock a formula" permission. An administrator will assign it to
 * any role (for example a Lab Director) from the admin console.
 */
export const UNLOCK_FORMULA_ROLES: readonly string[] = ["SYSTEM_ADMINISTRATOR"]

/**
 * True when the session's roles include at least one role in
 * `UNLOCK_FORMULA_ROLES`. Returns false when the session carries no roles.
 */
export function hasUnlockFormulaPermission(roles: readonly string[] | undefined): boolean {
  if (!roles) return false
  return roles.some((role) => UNLOCK_FORMULA_ROLES.includes(role))
}
