CREATE TABLE audit_events (
  id UUID PRIMARY KEY,
  application_id UUID NOT NULL,
  actor VARCHAR(255) NOT NULL,
  action VARCHAR(40) NOT NULL,
  occurred_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_audit_events_time ON audit_events(occurred_at DESC);
CREATE INDEX idx_audit_events_application ON audit_events(application_id);
