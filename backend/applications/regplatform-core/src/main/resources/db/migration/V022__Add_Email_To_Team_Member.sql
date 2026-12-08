-- ============================================
-- V022: Add Email To Team Member
-- ============================================
-- Adds the Keycloak email claim to team_member so that "My Work"/project
-- assignment can match the authenticated user by email (a stable identity)
-- instead of username alone. Nullable: existing rows were created lazily
-- from a username with no email on file; new rows are always created with
-- one from the JWT going forward, and existing rows are backfilled with
-- their email the next time that user authenticates (see
-- TeamMemberService#findOrCreateByUsernameAndEmail).

ALTER TABLE team_member ADD COLUMN email VARCHAR(255);

CREATE UNIQUE INDEX IF NOT EXISTS uq_team_member_email ON team_member (email) WHERE email IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_team_member_email ON team_member (email);
