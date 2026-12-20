ALTER TABLE kyc_applications ADD COLUMN review_note VARCHAR(500);
CREATE INDEX idx_kyc_review_queue ON kyc_applications(status, updated_at DESC);
CREATE TABLE audit_outbox (
  id UUID PRIMARY KEY,
  application_id UUID NOT NULL,
  actor VARCHAR(255) NOT NULL,
  action VARCHAR(40) NOT NULL,
  occurred_at TIMESTAMPTZ NOT NULL,
  next_attempt_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  attempts INTEGER NOT NULL DEFAULT 0
);
CREATE INDEX idx_audit_outbox_delivery ON audit_outbox(next_attempt_at);
