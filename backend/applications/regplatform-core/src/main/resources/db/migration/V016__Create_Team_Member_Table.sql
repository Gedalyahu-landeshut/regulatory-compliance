-- ============================================
-- V016: Create Team Member Table
-- ============================================
-- Creates the team_member table backing Formulation Project team assignment
-- (MP-605/MP-606/MP-607). Team members are created lazily from the
-- authenticated username the first time they are assigned to a project -
-- there is no separate user-management UI for this table.

CREATE TABLE IF NOT EXISTS team_member (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username      VARCHAR(100) NOT NULL,
    display_name  VARCHAR(255) NOT NULL,
    initials      VARCHAR(10) NOT NULL,
    active        BOOLEAN NOT NULL DEFAULT TRUE,
    created_date  TIMESTAMP WITH TIME ZONE,
    modified_date TIMESTAMP WITH TIME ZONE,
    created_by    VARCHAR(100),
    modified_by   VARCHAR(100),

    CONSTRAINT uq_team_member_username UNIQUE (username)
);

CREATE INDEX IF NOT EXISTS idx_team_member_username ON team_member (username);
CREATE INDEX IF NOT EXISTS idx_team_member_active ON team_member (active);
