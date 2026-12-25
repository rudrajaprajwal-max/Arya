-- ARYA Client Intelligence Ecosystem — SQLite schema draft v1
-- Design baseline only. Apply through a versioned migration after code review.
PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS workspaces (
  id TEXT PRIMARY KEY,
  name TEXT NOT NULL,
  workspace_type TEXT NOT NULL DEFAULT 'practice',
  timezone TEXT NOT NULL DEFAULT 'Asia/Kolkata',
  currency_code TEXT NOT NULL DEFAULT 'INR',
  created_at TEXT NOT NULL,
  updated_at TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS workspace_members (
  id TEXT PRIMARY KEY,
  workspace_id TEXT NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
  user_ref TEXT NOT NULL,
  role TEXT NOT NULL CHECK(role IN ('owner','admin','practitioner','staff','viewer')),
  status TEXT NOT NULL DEFAULT 'active' CHECK(status IN ('active','invited','suspended','revoked')),
  created_at TEXT NOT NULL,
  UNIQUE(workspace_id,user_ref)
);

CREATE TABLE IF NOT EXISTS clients (
  id TEXT PRIMARY KEY,
  workspace_id TEXT NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
  client_code TEXT NOT NULL,
  full_name TEXT NOT NULL,
  phone TEXT,
  whatsapp TEXT,
  email TEXT,
  address TEXT,
  date_of_birth TEXT,
  birth_time TEXT,
  birth_place TEXT,
  timezone TEXT,
  preferred_language TEXT,
  preferred_channel TEXT,
  lifecycle_status TEXT NOT NULL DEFAULT 'active',
  source TEXT,
  first_contact_at TEXT,
  first_visit_at TEXT,
  notes TEXT,
  created_at TEXT NOT NULL,
  updated_at TEXT NOT NULL,
  deleted_at TEXT,
  UNIQUE(workspace_id,client_code)
);

CREATE TABLE IF NOT EXISTS leads (
  id TEXT PRIMARY KEY,
  workspace_id TEXT NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
  client_id TEXT REFERENCES clients(id) ON DELETE SET NULL,
  display_name TEXT NOT NULL,
  contact_value TEXT,
  source TEXT,
  campaign TEXT,
  referrer_client_id TEXT REFERENCES clients(id) ON DELETE SET NULL,
  stage TEXT NOT NULL CHECK(stage IN ('new','contacted','interested','consultation_booked','converted','not_converted','archived')),
  next_action_at TEXT,
  lost_reason TEXT,
  created_at TEXT NOT NULL,
  updated_at TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS client_relationships (
  id TEXT PRIMARY KEY,
  workspace_id TEXT NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
  from_client_id TEXT NOT NULL REFERENCES clients(id) ON DELETE CASCADE,
  to_client_id TEXT NOT NULL REFERENCES clients(id) ON DELETE CASCADE,
  relationship_type TEXT NOT NULL,
  consent_record_id TEXT,
  created_at TEXT NOT NULL,
  CHECK(from_client_id <> to_client_id),
  UNIQUE(workspace_id,from_client_id,to_client_id,relationship_type)
);

CREATE TABLE IF NOT EXISTS appointments (
  id TEXT PRIMARY KEY,
  workspace_id TEXT NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
  client_id TEXT NOT NULL REFERENCES clients(id) ON DELETE CASCADE,
  starts_at TEXT NOT NULL,
  ends_at TEXT,
  timezone TEXT NOT NULL,
  status TEXT NOT NULL DEFAULT 'booked',
  service_code TEXT,
  fee_minor INTEGER,
  currency_code TEXT NOT NULL DEFAULT 'INR',
  location_or_channel TEXT,
  reminder_state TEXT,
  created_at TEXT NOT NULL,
  updated_at TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS sessions (
  id TEXT PRIMARY KEY,
  workspace_id TEXT NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
  client_id TEXT NOT NULL REFERENCES clients(id) ON DELETE CASCADE,
  appointment_id TEXT REFERENCES appointments(id) ON DELETE SET NULL,
  session_at TEXT NOT NULL,
  service_code TEXT,
  duration_minutes INTEGER,
  practitioner_notes TEXT,
  client_reported_feedback TEXT,
  practitioner_observations TEXT,
  action_items_json TEXT NOT NULL DEFAULT '[]',
  next_session_at TEXT,
  created_by TEXT,
  created_at TEXT NOT NULL,
  updated_at TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS ledger_entries (
  id TEXT PRIMARY KEY,
  workspace_id TEXT NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
  client_id TEXT REFERENCES clients(id) ON DELETE SET NULL,
  session_id TEXT REFERENCES sessions(id) ON DELETE SET NULL,
  entry_type TEXT NOT NULL CHECK(entry_type IN ('income','expense','refund','discount','adjustment')),
  amount_minor INTEGER NOT NULL CHECK(amount_minor >= 0),
  currency_code TEXT NOT NULL DEFAULT 'INR',
  category TEXT NOT NULL,
  occurred_at TEXT NOT NULL,
  reference_code TEXT,
  notes TEXT,
  created_by TEXT,
  created_at TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS payment_allocations (
  id TEXT PRIMARY KEY,
  workspace_id TEXT NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
  ledger_entry_id TEXT NOT NULL REFERENCES ledger_entries(id) ON DELETE CASCADE,
  invoice_id TEXT,
  allocated_minor INTEGER NOT NULL CHECK(allocated_minor >= 0),
  created_at TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS invoices (
  id TEXT PRIMARY KEY,
  workspace_id TEXT NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
  client_id TEXT NOT NULL REFERENCES clients(id) ON DELETE CASCADE,
  invoice_number TEXT NOT NULL,
  status TEXT NOT NULL DEFAULT 'draft',
  subtotal_minor INTEGER NOT NULL,
  discount_minor INTEGER NOT NULL DEFAULT 0,
  total_minor INTEGER NOT NULL,
  currency_code TEXT NOT NULL DEFAULT 'INR',
  issued_at TEXT,
  due_at TEXT,
  created_at TEXT NOT NULL,
  UNIQUE(workspace_id,invoice_number)
);

CREATE TABLE IF NOT EXISTS consent_records (
  id TEXT PRIMARY KEY,
  workspace_id TEXT NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
  client_id TEXT NOT NULL REFERENCES clients(id) ON DELETE CASCADE,
  purpose TEXT NOT NULL CHECK(purpose IN ('storage','ai_processing','report_generation','report_sharing','marketing','portal','cloud_sync','relationship_link')),
  status TEXT NOT NULL CHECK(status IN ('granted','withdrawn','denied','expired')),
  policy_version TEXT NOT NULL,
  captured_at TEXT NOT NULL,
  withdrawn_at TEXT,
  evidence_ref TEXT,
  captured_by TEXT
);

CREATE TABLE IF NOT EXISTS client_memory_facts (
  id TEXT PRIMARY KEY,
  workspace_id TEXT NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
  client_id TEXT NOT NULL REFERENCES clients(id) ON DELETE CASCADE,
  fact_type TEXT NOT NULL,
  fact_text TEXT NOT NULL,
  source_table TEXT NOT NULL,
  source_record_id TEXT NOT NULL,
  confidence REAL,
  review_status TEXT NOT NULL DEFAULT 'unreviewed' CHECK(review_status IN ('unreviewed','confirmed','rejected','superseded')),
  sensitive INTEGER NOT NULL DEFAULT 0 CHECK(sensitive IN (0,1)),
  created_at TEXT NOT NULL,
  updated_at TEXT NOT NULL,
  expires_at TEXT
);

CREATE TABLE IF NOT EXISTS client_files (
  id TEXT PRIMARY KEY,
  workspace_id TEXT NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
  client_id TEXT NOT NULL REFERENCES clients(id) ON DELETE CASCADE,
  category TEXT NOT NULL,
  display_name TEXT NOT NULL,
  encrypted_object_ref TEXT NOT NULL,
  mime_type TEXT,
  byte_size INTEGER,
  checksum_sha256 TEXT,
  visibility TEXT NOT NULL DEFAULT 'private' CHECK(visibility IN ('private','portal_shared')),
  uploaded_at TEXT NOT NULL,
  uploaded_by TEXT
);

CREATE TABLE IF NOT EXISTS recommendations (
  id TEXT PRIMARY KEY,
  workspace_id TEXT NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
  client_id TEXT REFERENCES clients(id) ON DELETE CASCADE,
  recommendation_type TEXT NOT NULL,
  reason TEXT NOT NULL,
  evidence_json TEXT NOT NULL DEFAULT '[]',
  confidence REAL,
  status TEXT NOT NULL DEFAULT 'pending' CHECK(status IN ('pending','accepted','dismissed','expired','completed')),
  proposed_action_json TEXT NOT NULL,
  expires_at TEXT,
  created_at TEXT NOT NULL,
  reviewed_at TEXT,
  reviewed_by TEXT
);

CREATE TABLE IF NOT EXISTS workflow_definitions (
  id TEXT PRIMARY KEY,
  workspace_id TEXT NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
  name TEXT NOT NULL,
  version INTEGER NOT NULL,
  trigger_json TEXT NOT NULL,
  conditions_json TEXT NOT NULL DEFAULT '[]',
  proposed_action_json TEXT NOT NULL,
  approval_mode TEXT NOT NULL DEFAULT 'always' CHECK(approval_mode IN ('always','owner_only','disabled')),
  enabled INTEGER NOT NULL DEFAULT 0 CHECK(enabled IN (0,1)),
  created_at TEXT NOT NULL,
  updated_at TEXT NOT NULL,
  UNIQUE(workspace_id,name,version)
);

CREATE TABLE IF NOT EXISTS workflow_runs (
  id TEXT PRIMARY KEY,
  workspace_id TEXT NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
  workflow_id TEXT NOT NULL REFERENCES workflow_definitions(id) ON DELETE CASCADE,
  status TEXT NOT NULL CHECK(status IN ('dry_run','awaiting_approval','approved','rejected','completed','failed','cancelled')),
  input_snapshot_json TEXT NOT NULL,
  result_json TEXT,
  started_at TEXT NOT NULL,
  completed_at TEXT,
  approved_by TEXT
);

CREATE TABLE IF NOT EXISTS audit_events (
  id TEXT PRIMARY KEY,
  workspace_id TEXT NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
  actor_ref TEXT NOT NULL,
  action TEXT NOT NULL,
  entity_type TEXT NOT NULL,
  entity_id TEXT NOT NULL,
  before_hash TEXT,
  after_hash TEXT,
  reason TEXT,
  occurred_at TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS portal_grants (
  id TEXT PRIMARY KEY,
  workspace_id TEXT NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
  client_id TEXT NOT NULL REFERENCES clients(id) ON DELETE CASCADE,
  token_hash TEXT NOT NULL,
  scope_json TEXT NOT NULL,
  expires_at TEXT NOT NULL,
  revoked_at TEXT,
  created_at TEXT NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_clients_workspace_name ON clients(workspace_id,full_name);
CREATE INDEX IF NOT EXISTS idx_leads_workspace_stage ON leads(workspace_id,stage,next_action_at);
CREATE INDEX IF NOT EXISTS idx_appointments_workspace_time ON appointments(workspace_id,starts_at);
CREATE INDEX IF NOT EXISTS idx_sessions_client_time ON sessions(client_id,session_at);
CREATE INDEX IF NOT EXISTS idx_ledger_workspace_date ON ledger_entries(workspace_id,occurred_at);
CREATE INDEX IF NOT EXISTS idx_memory_client_review ON client_memory_facts(client_id,review_status);
CREATE INDEX IF NOT EXISTS idx_recommendations_workspace_status ON recommendations(workspace_id,status,expires_at);
CREATE INDEX IF NOT EXISTS idx_audit_entity ON audit_events(workspace_id,entity_type,entity_id,occurred_at);

-- Security note: encrypt sensitive columns/files at the application layer using keys
-- protected by Android Keystore; never store raw portal tokens or public file URLs.
